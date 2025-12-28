package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.FileDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FileDocumentRepository extends JpaRepository<FileDocument, Integer> {
    List<FileDocument> findByUploadedBy(String username);
}