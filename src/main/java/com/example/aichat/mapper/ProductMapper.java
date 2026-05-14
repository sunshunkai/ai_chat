package com.example.aichat.mapper;

import com.example.aichat.domain.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper {

    List<Product> searchByKeyword(@Param("keyword") String keyword);

    Product findById(@Param("id") Long id);
}
