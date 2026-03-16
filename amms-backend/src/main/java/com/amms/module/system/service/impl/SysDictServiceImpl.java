package com.amms.module.system.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.system.entity.SysDictItem;
import com.amms.module.system.mapper.SysDictItemMapper;
import com.amms.module.system.service.SysDictService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

/**
 * Default dictionary service implementation.
 */
@Service
@RequiredArgsConstructor
public class SysDictServiceImpl implements SysDictService {

    private static final Set<String> ALLOWED_DICT_TYPES = Set.of("MACHINE_TYPE", "WORK_TYPE", "PARTS_UNIT");

    private final SysDictItemMapper sysDictItemMapper;

    @Override
    public List<SysDictItem> getEnabledOptions(String dictType) {
        validateDictType(dictType);
        return sysDictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictType, dictType)
                .eq(SysDictItem::getStatus, 1)
                .orderByAsc(SysDictItem::getSort)
                .orderByAsc(SysDictItem::getId));
    }

    @Override
    public IPage<SysDictItem> getPage(Integer page, Integer size, String dictType, String itemValue, Integer status) {
        if (StringUtils.hasText(dictType)) {
            validateDictType(dictType);
        }
        Page<SysDictItem> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<SysDictItem> wrapper = new LambdaQueryWrapper<SysDictItem>()
                .eq(StringUtils.hasText(dictType), SysDictItem::getDictType, dictType)
                .like(StringUtils.hasText(itemValue), SysDictItem::getItemValue, itemValue)
                .eq(status != null, SysDictItem::getStatus, status)
                .orderByDesc(SysDictItem::getUpdateTime)
                .orderByDesc(SysDictItem::getCreateTime);
        return sysDictItemMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public void create(SysDictItem item) {
        validatePayload(item);
        assertNotDuplicate(item.getDictType(), item.getItemValue(), null);
        item.setDeleted(0);
        sysDictItemMapper.insert(item);
    }

    @Override
    public void update(Long id, SysDictItem item) {
        SysDictItem existing = sysDictItemMapper.selectById(id);
        if (existing == null) {
            throw new BizException("字典项不存在");
        }
        validatePayload(item);
        assertNotDuplicate(item.getDictType(), item.getItemValue(), id);
        SysDictItem update = new SysDictItem();
        update.setId(id);
        update.setDictType(item.getDictType());
        update.setItemValue(item.getItemValue());
        update.setSort(item.getSort());
        update.setStatus(item.getStatus());
        update.setRemark(item.getRemark());
        sysDictItemMapper.updateById(update);
    }

    @Override
    public void delete(Long id) {
        SysDictItem existing = sysDictItemMapper.selectById(id);
        if (existing == null) {
            throw new BizException("字典项不存在");
        }
        sysDictItemMapper.deleteById(id);
    }

    private void validateDictType(String dictType) {
        if (!StringUtils.hasText(dictType) || !ALLOWED_DICT_TYPES.contains(dictType)) {
            throw new BizException("字典类型不合法");
        }
    }

    private void validatePayload(SysDictItem item) {
        if (item == null) {
            throw new BizException("字典项参数不能为空");
        }
        validateDictType(item.getDictType());
        if (!StringUtils.hasText(item.getItemValue())) {
            throw new BizException("字典值不能为空");
        }
        item.setItemValue(item.getItemValue().trim());
        if (item.getSort() == null) {
            item.setSort(0);
        }
        if (item.getStatus() == null) {
            item.setStatus(1);
        }
        if (item.getStatus() != 0 && item.getStatus() != 1) {
            throw new BizException("状态值不合法");
        }
    }

    private void assertNotDuplicate(String dictType, String itemValue, Long excludeId) {
        LambdaQueryWrapper<SysDictItem> wrapper = new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictType, dictType)
                .eq(SysDictItem::getItemValue, itemValue)
                .ne(excludeId != null, SysDictItem::getId, excludeId);
        Long count = sysDictItemMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BizException("同类型下字典值已存在");
        }
    }
}