package com.realtimechat.chat.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "chat_room_members",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"room_id", "user_id"}
        )
    }
)
public class ChatRoomMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private ChatRoom room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public ChatRoomMember() {
    }

    public ChatRoomMember(ChatRoom room, User user) {
        this.room = room;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public ChatRoom getRoom() {
        return room;
    }

    public User getUser() {
        return user;
    }

    public void setRoom(ChatRoom room) {
        this.room = room;
    }

    public void setUser(User user) {
        this.user = user;
    }
}