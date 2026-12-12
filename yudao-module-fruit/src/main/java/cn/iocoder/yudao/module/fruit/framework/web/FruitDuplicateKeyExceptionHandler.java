package cn.iocoder.yudao.module.fruit.framework.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.apache.ibatis.exceptions.PersistenceException;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;

import java.sql.SQLIntegrityConstraintViolationException;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.DUPLICATE_KEY;

/**
 * fruit 模块唯一键冲突兜底（D13-C′）。
 *
 * 先于全局 GlobalExceptionHandler(@Order(0))，只处理唯一键冲突并返回友好业务错误：
 * 1. {@link DuplicateKeyException}：单行 insert/update 经 Spring 翻译后的冲突
 * 2. {@link PersistenceException}：MP updateBatch/insertBatch 走原生批处理，
 *    冲突以 BatchExecutorException → BatchUpdateException 形式抛出，未经 Spring 翻译
 *
 * PersistenceException 仅在 cause 链确证为唯一键冲突时转换；其它 DB 异常原样上抛，
 * 交回全局处理器，不做任何吞没。
 */
@RestControllerAdvice(basePackages = "cn.iocoder.yudao.module.fruit")
@Order(-1)
@Slf4j
public class FruitDuplicateKeyExceptionHandler {

    @ExceptionHandler(DuplicateKeyException.class)
    public CommonResult<?> duplicateKeyExceptionHandler(DuplicateKeyException ex) {
        return friendly(ex);
    }

    @ExceptionHandler(PersistenceException.class)
    public CommonResult<?> persistenceExceptionHandler(PersistenceException ex) throws PersistenceException {
        if (!isDuplicateKey(ex)) {
            throw ex; // 非唯一键冲突：原样上抛，交回全局处理器
        }
        return friendly(ex);
    }

    private CommonResult<?> friendly(Throwable ex) {
        log.warn("[duplicateKey][唯一键冲突（可能为并发或已删除记录占码）] {}", ex.getMessage());
        return CommonResult.error(exception(DUPLICATE_KEY));
    }

    private boolean isDuplicateKey(Throwable ex) {
        for (Throwable t = ex; t != null; t = (t.getCause() == t ? null : t.getCause())) {
            if (t instanceof SQLIntegrityConstraintViolationException
                    || t instanceof DuplicateKeyException) {
                return true;
            }
        }
        return false;
    }

}
