package com.example.web.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User 模型测试")
class UserTest {

    @Test
    @DisplayName("创建用户 - 默认构造")
    void testDefaultConstructor() {
        User user = new User();
        assertEquals(0, user.getId());
        assertNull(user.getName());
        assertNull(user.getEmail());
    }

    @Test
    @DisplayName("创建用户 - 参数构造")
    void testParameterizedConstructor() {
        User user = new User(1, "张三", "zhangsan@example.com");
        assertEquals(1, user.getId());
        assertEquals("张三", user.getName());
        assertEquals("zhangsan@example.com", user.getEmail());
    }

    @Test
    @DisplayName("验证有效用户")
    void testValidUser() {
        User user = new User(1, "张三", "zhangsan@example.com");
        assertTrue(user.isValid());
    }

    @Test
    @DisplayName("验证无效用户 - 名称为空")
    void testInvalidUserEmptyName() {
        User user = new User(1, "", "zhangsan@example.com");
        assertFalse(user.isValid());
    }

    @Test
    @DisplayName("验证无效用户 - 名称为null")
    void testInvalidUserNullName() {
        User user = new User(1, null, "zhangsan@example.com");
        assertFalse(user.isValid());
    }

    @Test
    @DisplayName("验证无效用户 - 邮箱为空")
    void testInvalidUserEmptyEmail() {
        User user = new User(1, "张三", "");
        assertFalse(user.isValid());
    }

    @Test
    @DisplayName("验证无效用户 - 邮箱格式错误")
    void testInvalidUserBadEmail() {
        User user = new User(1, "张三", "invalid-email");
        assertFalse(user.isValid());
    }

    @Test
    @DisplayName("Getter/Setter 测试")
    void testGetterSetter() {
        User user = new User();
        user.setId(10);
        user.setName("李四");
        user.setEmail("lisi@example.com");

        assertEquals(10, user.getId());
        assertEquals("李四", user.getName());
        assertEquals("lisi@example.com", user.getEmail());
    }

    @Test
    @DisplayName("toString 格式测试")
    void testToString() {
        User user = new User(1, "张三", "zhangsan@example.com");
        String str = user.toString();
        assertTrue(str.contains("张三"));
        assertTrue(str.contains("zhangsan@example.com"));
    }
}
