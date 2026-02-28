package com.desmond.mapeventsapp.persistence.entity;

/*
 * POJO for storing user credentials
 */

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserCredentials
{
    private String username;

    private String password;
}
