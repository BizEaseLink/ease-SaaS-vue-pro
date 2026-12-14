package cn.iocoder.yudao.module.fruit.service.product;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.product.vo.ProductSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceExceptionCode;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.DICT_DATA_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

/**
 * {@link ProductServiceImpl} 的单元测试类
 *
 * @author backend-dev
 */
@Import(ProductServiceImpl.class)
public class ProductServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ProductServiceImpl productService;

    @MockBean
    private ProductMapper productMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private FruitTypeMapper fruitTypeMapper;
    @MockBean
    private DictDataApi dictDataApi;

    // ========== createProduct ==========

    @Test
    public void testCreateProduct_categoryValid() {
        // 场景：分类合法，字典校验通过，创建流程正常执行
        ProductSaveReqVO reqVO = buildSaveReqVO("RAW");
        // mock 品种存在、编码不冲突
        when(fruitTypeMapper.selectById(any())).thenReturn(new cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO());
        when(productMapper.selectByCodeIncludeDeleted(any())).thenReturn(null);

        assertDoesNotThrow(() -> productService.createProduct(reqVO));
    }

    @Test
    public void testCreateProduct_categoryInvalid() {
        // 场景：分类不在字典中，字典校验拒绝，抛 DICT_DATA_NOT_EXISTS
        ProductSaveReqVO reqVO = buildSaveReqVO("FROZEN");
        when(fruitTypeMapper.selectById(any())).thenReturn(new cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO());
        // mock 字典校验抛出 DICT_DATA_NOT_EXISTS
        doThrow(new ServiceException(DICT_DATA_NOT_EXISTS))
                .when(dictDataApi).validateDictDataList(eq("FRUIT_PRODUCT_CATEGORY"), any());

        assertServiceException(() -> productService.createProduct(reqVO), DICT_DATA_NOT_EXISTS);
    }

    @Test
    public void testCreateProduct_categoryBlank() {
        // 场景：分类为空，直接抛 PRODUCT_CATEGORY_INVALID（不走字典）
        ProductSaveReqVO reqVO = buildSaveReqVO(null);
        when(fruitTypeMapper.selectById(any())).thenReturn(new cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO());

        assertServiceException(() -> productService.createProduct(reqVO), PRODUCT_CATEGORY_INVALID);
    }

    // ========== updateProduct ==========

    @Test
    public void testUpdateProduct_categoryInvalid() {
        // 场景：更新时分类非法，字典校验拒绝
        ProductSaveReqVO reqVO = buildSaveReqVO("FROZEN");
        reqVO.setId(randomLongId());
        when(productMapper.selectById(any())).thenReturn(buildProduct("RAW"));
        when(fruitTypeMapper.selectById(any())).thenReturn(new cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO());
        doThrow(new ServiceException(DICT_DATA_NOT_EXISTS))
                .when(dictDataApi).validateDictDataList(eq("FRUIT_PRODUCT_CATEGORY"), any());

        assertServiceException(() -> productService.updateProduct(reqVO), DICT_DATA_NOT_EXISTS);
    }

    // ========== validateProductCategories（通用方法） ==========

    @Test
    public void testValidateProductCategories_allRaw_allowed() {
        // 场景：产品分类均为 RAW，允许集合含 RAW，放行
        ProductDO product1 = buildProduct("RAW");
        ProductDO product2 = buildProduct("RAW");
        Set<String> allowed = new HashSet<>(Collections.singletonList("RAW"));
        when(productMapper.selectByIds(any())).thenReturn(Arrays.asList(product1, product2));

        assertDoesNotThrow(() ->
                productService.validateProductCategories(Arrays.asList(product1.getId(), product2.getId()), allowed));
    }

    @Test
    public void testValidateProductCategories_finishedNotAllowed() {
        // 场景：产品分类为 FINISHED，允许集合仅 RAW，抛 PRODUCT_CATEGORY_NOT_ALLOWED
        ProductDO product = buildProduct("FINISHED");
        Set<String> allowed = new HashSet<>(Collections.singletonList("RAW"));
        when(productMapper.selectByIds(any())).thenReturn(Collections.singletonList(product));

        assertServiceException(() ->
                productService.validateProductCategories(Collections.singletonList(product.getId()), allowed),
                PRODUCT_CATEGORY_NOT_ALLOWED);
    }

    @Test
    public void testValidateProductCategories_productNotExists() {
        // 场景：产品不存在，抛 PRODUCT_NOT_EXISTS
        Set<String> allowed = new HashSet<>(Collections.singletonList("RAW"));
        when(productMapper.selectByIds(any())).thenReturn(Collections.emptyList());

        assertServiceException(() ->
                productService.validateProductCategories(Collections.singletonList(999L), allowed),
                PRODUCT_NOT_EXISTS);
    }

    @Test
    public void testValidateProductCategories_emptyIds() {
        // 场景：空集合，直接放行不查库
        assertDoesNotThrow(() ->
                productService.validateProductCategories(Collections.emptyList(),
                        new HashSet<>(Collections.singletonList("RAW"))));
    }

    @Test
    public void testValidateProductCategories_finishedAndSemiAllowed() {
        // 场景：成品入库允许集合 {FINISHED, SEMI_FINISHED}，两类产品均放行
        ProductDO finished = buildProduct("FINISHED");
        ProductDO semi = buildProduct("SEMI_FINISHED");
        Set<String> allowed = new HashSet<>(Arrays.asList("FINISHED", "SEMI_FINISHED"));
        when(productMapper.selectByIds(any())).thenReturn(Arrays.asList(finished, semi));

        assertDoesNotThrow(() ->
                productService.validateProductCategories(Arrays.asList(finished.getId(), semi.getId()), allowed));
    }

    @Test
    public void testValidateProductCategories_otherNotAllowed() {
        // 场景：产品分类为 OTHER（其他），业务单据允许集合不含 OTHER，抛 PRODUCT_CATEGORY_NOT_ALLOWED
        ProductDO product = buildProduct("OTHER");
        Set<String> allowed = new HashSet<>(Collections.singletonList("RAW"));
        when(productMapper.selectByIds(any())).thenReturn(Collections.singletonList(product));

        assertServiceException(() ->
                productService.validateProductCategories(Collections.singletonList(product.getId()), allowed),
                PRODUCT_CATEGORY_NOT_ALLOWED);
    }

    // ========== 构造方法 ==========

    private ProductDO buildProduct(String category) {
        ProductDO product = new ProductDO();
        product.setId(randomLongId());
        product.setCode("TEST-PRODUCT-001");
        product.setName("测试产品");
        product.setCategory(category);
        return product;
    }

    private ProductSaveReqVO buildSaveReqVO(String category) {
        ProductSaveReqVO reqVO = new ProductSaveReqVO();
        reqVO.setCode("TEST-PRODUCT-001");
        reqVO.setName("测试产品");
        reqVO.setFruitTypeId(randomLongId());
        reqVO.setCategory(category);
        reqVO.setUnit("kg");
        reqVO.setStatus(0);
        return reqVO;
    }

}
