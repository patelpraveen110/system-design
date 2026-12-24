package system_design.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import system_design.entity.User;
import system_design.model.UserDetails;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastModified", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    User toEntity(UserDetails userDetails);
}
