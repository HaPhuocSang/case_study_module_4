package com.example.project_web_real_estate.service;

public interface IBaseService<T> {
    Iterable<T> findAll();
}
