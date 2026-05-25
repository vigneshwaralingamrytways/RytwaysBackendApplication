package com.rytways.repository;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.Region;
//import com.rytways.model.RegionRate;

@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {

	@Query(value = "select * from region where region_name= :regionName", nativeQuery = true)
	Optional<Region> findByName(@Param("regionName") String regionName);

}