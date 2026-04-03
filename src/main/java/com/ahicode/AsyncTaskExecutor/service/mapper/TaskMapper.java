package com.ahicode.AsyncTaskExecutor.service.mapper;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.service.task.ParamsConverter;
import com.ahicode.AsyncTaskExecutor.service.task.TaskTypeResolver;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ParamsConverter.class, TaskTypeResolver.class})
public interface TaskMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "result", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "startTime", ignore = true)
    @Mapping(target = "params", source = "request.params")
    @Mapping(target = "taskUuid", expression = "java(java.util.UUID.randomUUID())")
    TaskEntity toEntity(TaskRequest<?> request);
}
