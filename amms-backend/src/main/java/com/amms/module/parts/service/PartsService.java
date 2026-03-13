package com.amms.module.parts.service;

import com.amms.module.parts.entity.Parts;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.Map;

public interface PartsService {

    IPage<Parts> getPage(Integer page, Integer size, String partsName);

    void create(Parts parts);

    void update(Parts parts);

    void delete(Long id);

    void stockIn(Long id, Map<String, Object> params);

    void stockOut(Long id, Map<String, Object> params);
}
