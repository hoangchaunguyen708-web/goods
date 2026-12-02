package vn.ued.student_goods.features.support.entity;

import jakarta.persistence.*;
import java.time.Instant;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "support_replies")
public class SupportReply {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "reply_id")
    private Long replyId;
    @ManyToOne(optional = false) @JoinColumn(name = "support_id")
    private SupportRequest support;
    @ManyToOne(optional = false) @JoinColumn(name = "sender_id")
    private AppUser sender;
    @Column(name = "reply_content", nullable = false, columnDefinition = "TEXT")
    private String replyContent;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getReplyId() { return replyId; }
    public void setReplyId(Long replyId) { this.replyId = replyId; }

    public SupportRequest getSupport() { return support; }
    public void setSupport(SupportRequest support) { this.support = support; }

    public AppUser getSender() { return sender; }
    public void setSender(AppUser sender) { this.sender = sender; }

    public String getReplyContent() { return replyContent; }
    public void setReplyContent(String replyContent) { this.replyContent = replyContent; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
