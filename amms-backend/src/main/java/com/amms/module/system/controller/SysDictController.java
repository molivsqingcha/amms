package com.amms.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.amms.common.result.R;
import com.amms.module.system.entity.SysDictItem;
import com.amms.module.system.service.SysDictService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Dictionary management endpoints for machine type and work type.
 */
@RestController
@RequestMapping("/api/system/dicts")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictService sysDictService;

    /**
     * Returns enabled dictionary options for dropdown rendering.
     *
     * @param dictType dictionary type code
     * @return enabled dictionary options
     */
    @GetMapping("/options")
    public R<List<SysDictItem>> getOptions(@RequestParam String dictType) {
        return R.ok(sysDictService.getEnabledOptions(dictType));
    }

    /**
     * Returns paged dictionary items for maintenance.
     *
     * @param page current page
     * @param size page size
     * @param dictType dictionary type filter
     * @param itemValue dictionary value keyword filter
     * @param status status filter
     * @return paged dictionary data
     */
    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @GetMapping("/page")
    public R<IPage<SysDictItem>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String dictType,
            @RequestParam(required = false) String itemValue,
            @RequestParam(required = false) Integer status) {
        return R.ok(sysDictService.getPage(page, size, dictType, itemValue, status));
    }

    /**
     * Creates a new dictionary item.
     *
     * @param item dictionary payload
     * @return operation result
     */
    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @PostMapping
    public R<Void> create(@RequestBody SysDictItem item) {
        sysDictService.create(item);
        return R.ok();
    }

    /**
     * Updates an existing dictionary item.
     *
     * @param id dictionary item id
     * @param item dictionary payload
     * @return operation result
     */
    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysDictItem item) {
        sysDictService.update(id, item);
        return R.ok();
    }

    /**
     * Deletes a dictionary item.
     *
     * @param id dictionary item id
     * @return operation result
     */
    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        sysDictService.delete(id);
        return R.ok();
    }
}