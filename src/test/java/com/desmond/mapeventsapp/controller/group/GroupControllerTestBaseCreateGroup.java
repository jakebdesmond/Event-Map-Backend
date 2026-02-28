package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.dto.GroupDto;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestBaseCreateGroup extends GroupControllerTestBase
{
    private static long TEST_USER_ID = 3l;

    private void createGroupBase(String username, boolean groupDtoIsValid, boolean groupDtoNotNull, int eStatus) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        GroupDto dto = null;
        if(groupDtoNotNull)
        {
            dto = GroupGenerator.createGroupDto();
            if(!groupDtoIsValid)
            {
                dto.setGroupName(null);
            }
        }
        User sessionUser = createSessionUserAndMock(username, TEST_USER_ID);
        Group group = groupDtoIsValid && groupDtoNotNull ? new Group(dto, sessionUser) : null;
        if(group != null)
        {
            group.setId(0l);
        }
        Mockito.when(groupService.createGroupWithAuthentication(any(), any())).thenReturn(group);
        Consumer<ResultActions> handleMockResponse = (eStatus == 200 && group != null) ? ra -> {
            try {
                ra.andExpect(jsonPath("$.group.groupName").value(group.getGroupName()));
            } catch (Exception e) {e.printStackTrace();}
        } : ra -> {
            try {
                ra.andExpect(jsonPath("$.group.groupName").doesNotExist());
            } catch (Exception e) {e.printStackTrace();}
        };
        handleMockResponse.accept(mockMvc.perform(post("/groups")
                .headers(MockMVCHelper.buildHeaders(jwt))
                .characterEncoding("utf-8")
                .content(MockMVCHelper.asJsonString(dto))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().is(eStatus)));
    }

    //GC.CG.1
    @Test
    public void createGroup() throws Exception
    {
        String username = "testUser123";
        boolean groupDtoIsValid = true;
        boolean groupDtoNotNull = true;
        int eStatus = 200;
        createGroupBase(username, groupDtoIsValid, groupDtoNotNull, eStatus);
    }

    //GC.CG.3
    @Test
    public void createGroupDtoInvalid() throws Exception
    {
        String username = "testUser123";
        boolean groupDtoIsValid = false;
        boolean groupDtoNotNull = true;
        int eStatus = 400;
        createGroupBase(username, groupDtoIsValid, groupDtoNotNull, eStatus);
    }

    //GC.CG.4
    @Test
    public void createGroupDtoNull() throws Exception
    {
        String username = "testUser123";
        boolean groupDtoIsValid = false;
        boolean groupDtoNotNull = false;
        int eStatus = 400;
        createGroupBase(username, groupDtoIsValid, groupDtoNotNull, eStatus);
    }
}
