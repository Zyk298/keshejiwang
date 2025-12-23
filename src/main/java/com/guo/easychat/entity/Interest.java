package com.guo.easychat.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 兴趣标签实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Interest {

    /**
     * 标签ID
     */
    private Integer id;

    /**
     * 标签名称
     */
    private String name;

    /**
     * 标签分类
     */
    private String category;
}
