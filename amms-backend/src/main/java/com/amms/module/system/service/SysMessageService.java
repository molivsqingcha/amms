package com.amms.module.system.service;

import com.amms.module.system.entity.SysMessage;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface SysMessageService {

    void sendMessage(Long receiverId, String title, String content, String relType, Long relId);

    IPage<SysMessage> getMyMessages(Integer page, Integer size);

    void markRead(Long id);

    Long getUnreadCount();
}
