package com.amms.module.system.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.system.entity.SysMessage;
import com.amms.module.system.mapper.SysMessageMapper;
import com.amms.module.system.service.SysMessageService;
import com.amms.utils.SecurityUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SysMessageServiceImpl implements SysMessageService {

    private final SysMessageMapper sysMessageMapper;

    @Override
    public void sendMessage(Long receiverId, String title, String content, String relType, Long relId) {
        SysMessage message = new SysMessage();
        message.setReceiverId(receiverId);
        message.setTitle(title);
        message.setContent(content);
        message.setIsRead(0);
        message.setRelType(relType);
        message.setRelId(relId);
        sysMessageMapper.insert(message);
    }

    @Override
    public IPage<SysMessage> getMyMessages(Integer page, Integer size) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Page<SysMessage> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<SysMessage>()
                .eq(SysMessage::getReceiverId, currentUserId)
                .orderByAsc(SysMessage::getIsRead)
                .orderByDesc(SysMessage::getCreateTime);
        return sysMessageMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public void markRead(Long id) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        SysMessage message = sysMessageMapper.selectById(id);
        if (message == null || !message.getReceiverId().equals(currentUserId)) {
            throw new BizException("消息不存在或无权操作");
        }
        SysMessage update = new SysMessage();
        update.setId(id);
        update.setIsRead(1);
        sysMessageMapper.updateById(update);
    }

    @Override
    public Long getUnreadCount() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        return sysMessageMapper.selectCount(
                new LambdaQueryWrapper<SysMessage>()
                        .eq(SysMessage::getReceiverId, currentUserId)
                        .eq(SysMessage::getIsRead, 0)
        );
    }
}
