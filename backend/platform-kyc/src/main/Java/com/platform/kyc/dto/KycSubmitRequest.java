package com.platform.kyc.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class KycSubmitRequest {
    private Long userId;
    private String realName;
    private String idCardNo;
    private String idCardFront;
    private String idCardBack;
    private String selfiePhoto;
    private String country;
    private String nationality;
    private String gender;
    private LocalDate birthDate;
    private String address;
}