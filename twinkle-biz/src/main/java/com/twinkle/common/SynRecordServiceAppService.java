package com.twinkle.common;

import com.twinkle.common.service.ISynRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
@Slf4j
@Service
public class SynRecordServiceAppService {
    @Autowired
    private ISynRecordService synRecordService;

    @Async
    public void info(){

    }
}

