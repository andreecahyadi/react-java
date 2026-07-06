package com.user.management.models;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDto {
    private Integer id;
    private String username;
    private String name;
    private String role;
    private Integer status;
}
