package com.ubb.Domain;

import java.time.LocalDateTime;

public class Message extends Entity <Long>{
    private final Long fromId;
    private final Long toId;
    private final String content;
    private final LocalDateTime timestamp;

    public Message(Long fromId, Long toId, String content) {
        this.fromId = fromId;
        this.toId = toId;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }

    public Message(Long fromId, Long toId, String content, LocalDateTime timestamp) {
        this.fromId = fromId;
        this.toId = toId;
        this.content = content;
        this.timestamp = timestamp;
    }

    public Long getFromId() {
        return fromId;
    }
    public Long getToId() {
        return toId;
    }
    public String getContent() {
        return content;
    }
    public LocalDateTime getTimestamp() {
        return timestamp;
    }


    @Override
    public String toString() {
        return "Message{" +
                "id=" + getId() +
                ", fromId=" + fromId +
                ", toId=" + toId +
                ", content='" + content + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
