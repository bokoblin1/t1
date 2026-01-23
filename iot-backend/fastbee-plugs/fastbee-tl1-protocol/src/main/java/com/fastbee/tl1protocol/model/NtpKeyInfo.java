package com.fastbee.tl1protocol.model;

import java.io.Serializable;

/**
 * NTP密钥信息
 * 用于存储TFB-NTP盘的MD5密钥详细数据
 *
 * @author fastbee
 */
public class NtpKeyInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 密钥序号 (1-4) */
    private Integer index;

    /** 密钥ID */
    private String keyId;

    /** MD5密钥 */
    private String md5Key;

    public NtpKeyInfo() {
    }

    public NtpKeyInfo(Integer index) {
        this.index = index;
    }

    // Getters and Setters
    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getKeyId() {
        return keyId;
    }

    public void setKeyId(String keyId) {
        this.keyId = keyId;
    }

    public String getMd5Key() {
        return md5Key;
    }

    public void setMd5Key(String md5Key) {
        this.md5Key = md5Key;
    }

    @Override
    public String toString() {
        return "NtpKeyInfo{" +
                "index=" + index +
                ", keyId='" + keyId + '\'' +
                '}';
    }
}
