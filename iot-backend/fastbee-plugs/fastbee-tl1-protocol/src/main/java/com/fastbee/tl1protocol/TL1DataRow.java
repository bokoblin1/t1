package com.fastbee.tl1protocol;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * TL1响应数据行
 *
 * @author fastbee
 * @date 2026-01-11
 */
@Data
public class TL1DataRow {

    /** 接入标识符 */
    private String aid;

    private String data;

    /** 属性键值对 */
    private Map<String, String> attributes = new HashMap<>();

    /**
     * 添加属性
     */
    public void addAttribute(String key, String value) {
        attributes.put(key, value);
    }

    /**
     * 获取属性值
     */
    public String getAttribute(String key) {
        return attributes.get(key);
    }

    /**
     * 获取属性值，带默认值
     */
    public String getAttribute(String key, String defaultValue) {
        return attributes.getOrDefault(key, defaultValue);
    }

    /**
     * 获取整型属性值
     */
    public Integer getIntAttribute(String key) {
        String value = attributes.get(key);
        if (value != null && !value.isEmpty()) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 检查是否包含属性
     */
    public boolean hasAttribute(String key) {
        return attributes.containsKey(key);
    }
}
