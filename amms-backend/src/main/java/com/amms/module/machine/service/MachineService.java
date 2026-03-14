package com.amms.module.machine.service;

import com.amms.module.machine.entity.Machine;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MachineService {

    IPage<Machine> getPage(Integer page, Integer size, String machineName, String status);

    List<Machine> getAll();

    Machine getById(Long id);

    void save(Machine machine);

    void update(Machine machine);

    void scrap(Long id, String reason);

    void delete(Long id);

    String uploadImage(MultipartFile file);
}
