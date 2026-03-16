package com.amms.module.system.service;

import com.amms.module.system.entity.SysDictItem;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * Dictionary item management service.
 */
public interface SysDictService {

    /**
     * Returns enabled dictionary options by type.
     *
     * @param dictType dictionary type code
     * @return enabled options
     */
    List<SysDictItem> getEnabledOptions(String dictType);

    /**
     * Returns paged dictionary items for maintenance.
     *
     * @param page current page
     * @param size page size
     * @param dictType dictionary type code
     * @param itemValue dictionary value keyword
     * @param status enable status filter
     * @return paged dictionary items
     */
    IPage<SysDictItem> getPage(Integer page, Integer size, String dictType, String itemValue, Integer status);

    /**
     * Creates a dictionary item.
     *
     * @param item dictionary item
     */
    void create(SysDictItem item);

    /**
     * Updates a dictionary item.
     *
     * @param id dictionary item id
     * @param item dictionary item payload
     */
    void update(Long id, SysDictItem item);

    /**
     * Deletes a dictionary item.
     *
     * @param id dictionary item id
     */
    void delete(Long id);
}