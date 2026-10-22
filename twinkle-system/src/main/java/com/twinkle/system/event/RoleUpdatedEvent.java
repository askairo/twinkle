package com.twinkle.system.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RoleUpdatedEvent extends ApplicationEvent {

    private final String roleName;

    public RoleUpdatedEvent(Object source, String roleName) {
        super(source);
        this.roleName = roleName;
    }

}

