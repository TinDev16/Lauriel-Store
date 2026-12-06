package com.lauriel.store.repository;

import com.lauriel.store.entity.Province;
import com.lauriel.store.entity.enums.ActiveStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProvinceRepository extends JpaRepository<Province, Long> {
    List<Province> findByStatusOrderByDisplayOrderAscProvinceIdAsc(ActiveStatus status);
}
