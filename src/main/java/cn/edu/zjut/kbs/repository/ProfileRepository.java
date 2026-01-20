package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Integer> {
    boolean existsByEmail(String email);
}
