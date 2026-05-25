package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ClientUsers;
import com.rytways.model.Users;

@Repository
public interface ClientUserRepository extends JpaRepository<ClientUsers,Integer> {
	  
	  
	  Optional<ClientUsers> findById(int userId);
	  
	  // Additional methods for Password reset operation.
	  @Query(value = "select * from users u where u.email= :email", nativeQuery = true)
	   Optional<ClientUsers> findByEmail(@Param("email")String email);
	  
	  @Query(value = "select * from users u where u.user_id= :userId and u.password = :password", nativeQuery = true)
	   Optional<ClientUsers> findByUserIdAndPassword(@Param("userId")int userId,@Param("password")String password);

	List<ClientUsers> findByCustomerId(Long long1);

	Optional<ClientUsers> findByUserName(String username);

	
	  
	  	  
	 

	   
	    
}
