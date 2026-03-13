package com.amms.module.machine.service;

import com.amms.module.machine.entity.Machine;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.web.multipart.MultipartFile;

public interface MachineService {

    IPage<Machine> getPage(Integer page, Integer size, String machineName, String status);

    Machine getById(Long id);

    void save(Machine machine);

    void update(Machine machine);

    void scrap(Long id, String reason);

    String uploadImage(MultipartFile file);
}
