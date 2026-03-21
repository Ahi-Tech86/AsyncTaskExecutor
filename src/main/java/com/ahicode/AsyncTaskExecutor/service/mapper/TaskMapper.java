package com.ahicode.AsyncTaskExecutor.service.mapper;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.service.task.ParamsConverter;
import com.ahicode.AsyncTaskExecutor.service.task.TaskTypeResolver;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ParamsConverter.class, TaskTypeResolver.class})
public interface TaskMapper {

    @Mapping(target = "type", ignore = true)
    @Mapping(target = "params", source = "request.params")
    TaskEntity toEntity(TaskRequest<?> request);
}
