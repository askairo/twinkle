package com.twinkle.system.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class SysUserUpdatedEvent extends ApplicationEvent {

    private final String userName; ;

    public SysUserUpdatedEvent(Object source, String userName) {
        super(source);
        this.userName = userName;
    }

}

