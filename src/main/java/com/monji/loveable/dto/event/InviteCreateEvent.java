package com.monji.loveable.dto.event;

public record InviteCreateEvent (
        String email,
        String projectName,
        String inviterName,
        String token
){
}
