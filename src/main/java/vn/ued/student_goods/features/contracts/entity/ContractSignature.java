package vn.ued.student_goods.features.contracts.entity;

import jakarta.persistence.*;
import java.time.Instant;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "contract_signatures", uniqueConstraints = @UniqueConstraint(columnNames = {"contract_id", "signer_id"}))
public class ContractSignature {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "signature_id")
    private Long signatureId;
    @ManyToOne(optional = false) @JoinColumn(name = "contract_id")
    private RentalContract contract;
    @ManyToOne(optional = false) @JoinColumn(name = "signer_id")
    private AppUser signer;
    @Column(name = "signature_image", columnDefinition = "TEXT")
    private String signatureImage;
    @Column(name = "signed_at")
    private Instant signedAt;
    @Column(name = "signature_status", nullable = false, length = 15)
    private String signatureStatus = "WAITING";

    public boolean isSigned() { return "SIGNED".equals(signatureStatus); }

    public Long getSignatureId() { return signatureId; }
    public void setSignatureId(Long signatureId) { this.signatureId = signatureId; }

    public RentalContract getContract() { return contract; }
    public void setContract(RentalContract contract) { this.contract = contract; }

    public AppUser getSigner() { return signer; }
    public void setSigner(AppUser signer) { this.signer = signer; }

    public String getSignatureImage() { return signatureImage; }
    public void setSignatureImage(String signatureImage) { this.signatureImage = signatureImage; }

    public Instant getSignedAt() { return signedAt; }
    public void setSignedAt(Instant signedAt) { this.signedAt = signedAt; }

    public String getSignatureStatus() { return signatureStatus; }
    public void setSignatureStatus(String signatureStatus) { this.signatureStatus = signatureStatus; }
}
