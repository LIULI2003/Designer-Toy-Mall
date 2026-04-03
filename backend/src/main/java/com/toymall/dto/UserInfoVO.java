package com.toymall.dto;

import lombok.Data;

@Data
public class UserInfoVO {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String address;
}
