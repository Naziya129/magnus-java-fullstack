
package com.magnus.magnus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.magnus.magnus.entity.GeneralSetting;

@Repository
public interface GeneralSettingRepository extends JpaRepository<GeneralSetting, Long> {

}
