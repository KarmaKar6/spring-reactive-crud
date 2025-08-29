package main.java.com.tiket.tix.hotel.integrator.framework.rest.web.dto;

import main.java.com.tiket.tix.hotel.integrator.framework.rest.web.model.User;

public final class Mappers {
    private Mappers() {}

    public static User toModel(UserDto dto) {
        if (dto == null) return null;
        return User.builder()
                .id(dto.getId())
                .name(dto.getName())
                .email(dto.getEmail())
                .build();
    }

    public static UserDto toDto(User model) {
        if (model == null) return null;
        UserDto dto = new UserDto();
        dto.setId(model.getId());
        dto.setName(model.getName());
        dto.setEmail(model.getEmail());
        return dto;
    }
}
