package com.monji.loveable.entity.project;

import com.monji.loveable.entity.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "project_files", uniqueConstraints = @UniqueConstraint(name = "uk_project_path", columnNames = {"project_id", "file_path"}))
public class ProjectFile {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "project_file_seq_gen")
    @SequenceGenerator(name = "project_file_seq_gen", sequenceName = "project_file_seq", initialValue = 1, allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "s3_key", nullable = false)
    private String s3Key;

    private Long sizeBytes;

    private String contentType;

    private String contentHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "updated_by", nullable = false)
    private User updatedBy;

    @UpdateTimestamp
    private Instant updatedAt;

    @CreationTimestamp
    private Instant createdAt;
}
