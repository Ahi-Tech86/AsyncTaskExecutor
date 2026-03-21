package com.ahicode.AsyncTaskExecutor.service;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ParamsConverter.class, TaskTypeResolver.class})
public interface TaskMapper {

    @Mapping(target = "type", ignore = true)
    @Mapping(target = "params", source = "request.params")
    TaskEntity toEntity(TaskRequest<?> request);
}
