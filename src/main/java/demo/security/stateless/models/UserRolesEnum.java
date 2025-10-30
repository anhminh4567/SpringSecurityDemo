package demo.security.stateless.models;

import lombok.Getter;

@Getter
public enum UserRolesEnum {
    USER(1),
    ADMIN(2);
    private final int roleValue;
    UserRolesEnum(int roleValue) {
        this.roleValue = roleValue;
    }

}
