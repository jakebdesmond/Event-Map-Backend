package com.desmond.mapeventsapp.security;

import com.desmond.mapeventsapp.persistence.entity.IEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.security.acls.domain.ObjectIdentityImpl;
import org.springframework.security.acls.domain.PrincipalSid;
import org.springframework.security.acls.model.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
public class PermissionService
{
    @Autowired
    private MutableAclService aclService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    //need to do some magic if user changes their username
    public void addPermissionForUser(IEntity targetEntity, Permission permission, String username)
    {
        //use ID because username can change
        final Sid sid = new PrincipalSid(username);
        addPermissionForSid(targetEntity, permission, sid);
    }

    public void removeAllPermissionsForUser(IEntity targetEntity, String username)
    {
        //use ID because username can change
        final Sid sid = new PrincipalSid(username);
        removeAllPermissionsForSid(targetEntity, sid);
    }

    public boolean aclContainsAceForUser(IEntity targetEntity, Permission permission, String username)
    {
        final Sid sid = new PrincipalSid(username);
        final ObjectIdentity objectIdentity = new ObjectIdentityImpl(targetEntity.getClass(), targetEntity.getId());
        List<Permission> permissions = new ArrayList<>();
        permissions.add(permission);
        List<Sid> sids = new ArrayList<>();
        sids.add(sid);
        MutableAcl acl = null;
        try {
            acl = (MutableAcl)aclService.readAclById(objectIdentity);
            return acl.isGranted(permissions, sids, false);
        } catch (NotFoundException nfe) {
            //ACL has not been created for targetEntity. what do?
        }

        return false;
    }

    //creates a dependency from one acl to another by setting the other as the parent acl
    public void addParentAclForEntity(@NotNull IEntity targetEntity, @NotNull IEntity parentEntity)
    {
        final TransactionTemplate transactionTemplate = createTransactionTemplate();

        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
                final ObjectIdentity objectIdentity = new ObjectIdentityImpl(targetEntity.getClass(), targetEntity.getId());
                final ObjectIdentity parentIdentity = parentEntity != null ? new ObjectIdentityImpl(parentEntity.getClass(), parentEntity.getId()) : null;

                MutableAcl acl = null;
                try {
                    acl = (MutableAcl)aclService.readAclById(objectIdentity);
                } catch (NotFoundException nfe) {
                    acl = aclService.createAcl(objectIdentity);
                    if(parentIdentity != null)
                    {
                        MutableAcl parentAcl = null;
                        try {
                            parentAcl = (MutableAcl)aclService.readAclById(parentIdentity);
                        } catch (NotFoundException nfeParent) {
                            parentAcl = aclService.createAcl(parentIdentity);
                        }
                        acl.setParent(parentAcl);
                        acl.setEntriesInheriting(true);
                    }
                }

                aclService.updateAcl(acl);
            }
        });
    }

    private TransactionTemplate createTransactionTemplate()
    {
        final TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return transactionTemplate;
    }

    private void addPermissionForSid(IEntity targetEntity, Permission permission, Sid sid)
    {
        final ObjectIdentity objectIdentity = new ObjectIdentityImpl(targetEntity.getClass(), targetEntity.getId());
        MutableAcl acl = null;

        try {
            acl = (MutableAcl)aclService.readAclById(objectIdentity);
        } catch (NotFoundException nfe) {
            createAclAddOwnerAce(objectIdentity, permission, sid);
        }

        if(acl != null) {
            addPermissionForSidAsAclOwner(acl, objectIdentity, permission, sid);
        }
    }

    //creates a new ACL and adds the permission as an ace for the owner
    private void createAclAddOwnerAce(ObjectIdentity objectIdentity, Permission permission, Sid sid) {
        //execute as a transaction. can I do this instead with @Transactional?
        final TransactionTemplate transactionTemplate = createTransactionTemplate();

        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
                MutableAcl acl = aclService.createAcl(objectIdentity);
                acl.insertAce(acl.getEntries().size(), permission, sid, true);
                aclService.updateAcl(acl);
            }
        });
    }

    //uses the owner's authentication to add the acl of a user
    private void addPermissionForSidAsAclOwner(MutableAcl acl, ObjectIdentity objectIdentity, Permission permission, Sid sid) {
        PrincipalSid ownerSid = (PrincipalSid)acl.getOwner();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        //spring ACL only cares if the principal (user name) is the same
        Authentication authentication = new UsernamePasswordAuthenticationToken(ownerSid.getPrincipal(), "doesnotmatter", AuthorityUtils.createAuthorityList("ROLE_USER"));
        //authentication.setAuthenticated(true);
        context.setAuthentication(authentication);

        SimpleAsyncTaskExecutor delegateExecutor = new SimpleAsyncTaskExecutor();
        ExecutorService delegateExecutorService = Executors.newSingleThreadExecutor();
        DelegatingSecurityContextExecutor executor = new DelegatingSecurityContextExecutor(delegateExecutorService, context);

        //runs with SecurityContext containing Authentication of ACL owner
        //does this need to be blocking? yes
        //it is possible to have 2 threads adding aces at the same time, which can cause duplicate keys
        boolean finished = false;
        Runnable ownerRunnable = new Runnable() {
            @Override
            public void run() {
                final TransactionTemplate transactionTemplate = createTransactionTemplate();

                transactionTemplate.execute(new TransactionCallbackWithoutResult() {
                    @Override
                    protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
                        acl.insertAce(acl.getEntries().size(), permission, sid, true);
                        aclService.updateAcl(acl);
                    }
                });
            }
        };

        executor.execute(ownerRunnable);
        //shut down the executor after it has finished the ownerRunnable task
        delegateExecutorService.shutdown();
        //block asynchronous task until completion to avoid race conditions:
        try {
            delegateExecutorService.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        }
        catch(InterruptedException e) {
            //i am not sure what would interupt this
        }
    }

    //if acl exists already, need to create a new security context in which the owner is the one who updates the acl
    private void addPermissionForSid2(IEntity targetEntity, Permission permission, Sid sid)
    {
        //execute as a transaction. can I do this instead with @Transactional?
        final TransactionTemplate transactionTemplate = createTransactionTemplate();

        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
                final ObjectIdentity objectIdentity = new ObjectIdentityImpl(targetEntity.getClass(), targetEntity.getId());

                MutableAcl acl = null;
                try {
                    acl = (MutableAcl)aclService.readAclById(objectIdentity);
                } catch (NotFoundException nfe) {
                    //transactional
                    acl = aclService.createAcl(objectIdentity);
                }

                acl.insertAce(acl.getEntries().size(), permission, sid, true);
                //transactional
                aclService.updateAcl(acl);
            }
        });
    }

    private void removeAllPermissionsForSid(IEntity targetEntity, Sid sid)
    {
        //execute as a transaction. can I do this instead with @Transactional?
        final TransactionTemplate transactionTemplate = createTransactionTemplate();

        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
                final ObjectIdentity objectIdentity = new ObjectIdentityImpl(targetEntity.getClass(), targetEntity.getId());

                MutableAcl acl = null;
                try {
                    acl = (MutableAcl)aclService.readAclById(objectIdentity);
                    List<Integer> toRemove = new ArrayList<>();
                    for(int i = 0; i < acl.getEntries().size(); i++)
                    {
                        AccessControlEntry ace = acl.getEntries().get(i);
                        if(ace.getSid().equals(sid))
                        {
                            toRemove.add(i);
                        }
                    }
                    for(int i = 0; i < toRemove.size(); i++)
                    {
                        int pos = toRemove.get(i) - i;
                        acl.deleteAce(pos);
                    }
                } catch (NotFoundException nfe) {
                    //harmless
                }
            }
        });
    }
}
