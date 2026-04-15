package cn.pantoria.server.Service;

import cn.pantoria.server.Entity.User;
import cn.pantoria.server.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * 创建人：  程序员Eighteen
 * 创建时间: 2026-03-28 14:00
 * 项目名称: Resume-Assistant
 * 文件名称: UserServiceTest
 * 公司名称: 万殿神阁有限公司
 */
@Slf4j
@SpringBootTest
public class UserServiceTest {
    @Resource
    private UserService userService;

    /**
     * 新增优化测试
     */
    @Test
    public void testInsert() {
        User user = new User();
        user.setUserName("测试删除");
        user.setUserAccount("testsc");
        user.setUserPassword("123");
        user.setStageId(1);
        boolean save = userService.save(user);
        System.out.println("新增：" + save);
    }

    /**
     * 查询所有用户
     */
    @Test
    public void testList() {
        List<User> list = userService.list();
        list.forEach(System.out::println);
    }

    /**
     * 更新用户信息
     */
    @Test
    public void testUpdate() {
        User user = new User();
        user.setUserId(3);
        user.setUserName("测试更新");
        boolean update = userService.updateById(user);
        System.out.println("更新：" + update);
    }

    /**
     * 删除用户信息
     */
    @Test
    public void testDelete() {
        boolean remove = userService.removeById(3);
        System.out.println("删除：" + remove);
    }

    /**
     * 构建分页对象
     */
    @Test
    public void testPage() {
        
        // 分页查询 - 查询所有数据
        int current = 1;
        int size = 5;
        Page<User> page = new Page<>(current, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        // 不设置任何条件，查询所有数据
        Page<User> userPage = userService.page(page, queryWrapper);
        log.info("总记录数：" + userPage.getTotal());
        System.out.println("总记录数：" + userPage.getTotal());
        System.out.println("当前页码：" + userPage.getCurrent());
        System.out.println("每页大小：" + userPage.getSize());
        System.out.println("分页查询：" + userPage.getRecords());
    }
}

