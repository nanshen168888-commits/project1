package com.platform.common.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 分页查询基类
 */
@Getter
@Setter
public class BasePageQuery implements Serializable {

    /**
     * 当前页
     */
    @Min(value = 1, message = "Page number must be greater than or equal to 1")
    private Integer page = 1;

    /**
     * 每页数量
     */
    @Min(value = 1, message = "Page size must be greater than or equal to 1")
    @Max(value = 100, message = "Page size cannot exceed 100")
    private Integer size = 20;

}