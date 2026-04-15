package cn.pantoria.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.pantoria.server.Entity.Attachment;
import cn.pantoria.server.service.AttachmentService;
import cn.pantoria.server.mapper.AttachmentMapper;
import org.springframework.stereotype.Service;

/**
* @author 32734
* @description 针对表【attachment】的数据库操作Service实现
* @createDate 2026-03-25 14:15:44
*/
@Service
public class AttachmentServiceImpl extends ServiceImpl<AttachmentMapper, Attachment>
    implements AttachmentService{

}




