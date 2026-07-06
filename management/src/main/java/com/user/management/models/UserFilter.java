package com.user.management.models;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserFilter {
    private String search;
    private Integer id;
    private String name;
}
