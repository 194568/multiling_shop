# 后端规格数据格式设计方案

## 1. 背景
在商品编辑页面 (`GoodsDialog.vue`)，当用户选择商品分类后，需要根据分类 ID 获取该分类下绑定的规格及其选项。前端将使用这些数据生成规格选择器（例如复选框组），供用户勾选该商品支持的规格值，进而生成 SKU 列表。

## 2. 接口设计

### 2.1 获取分类下的规格及选项
*   **URL**: `/Specification/findByProductTypeId` (建议路径，需与后端确认)
*   **Method**: `GET`
*   **Params**: 
    *   `productTypeId`: `Integer` (商品分类ID，必填)

### 2.2 响应数据结构 (JSON)

后端应返回一个包含规格列表的数组。每个规格对象应包含规格的基本信息以及该规格下的所有选项列表。

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "specName": "颜色",
      "productTypeId": 101,
      "options": [
        {
          "id": 1001,
          "optionName": "红色",
          "specId": 1
        },
        {
          "id": 1002,
          "optionName": "蓝色",
          "specId": 1
        },
        {
          "id": 1003,
          "optionName": "黑色",
          "specId": 1
        }
      ]
    },
    {
      "id": 2,
      "specName": "内存",
      "productTypeId": 101,
      "options": [
        {
          "id": 2001,
          "optionName": "8G",
          "specId": 2
        },
        {
          "id": 2002,
          "optionName": "16G",
          "specId": 2
        }
      ]
    }
  ]
}
```

### 2.3 字段说明

| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| `id` | Integer | 规格ID (Specification ID) |
| `specName` | String | 规格名称 (Specification Name) |
| `productTypeId` | Integer | 关联的商品分类ID |
| `options` | Array | 规格选项列表 |
| `options[].id` | Integer | 规格选项ID (Specification Option ID) |
| `options[].optionName` | String | 规格选项名称 (Specification Option Name) |
| `options[].specId` | Integer | 关联的规格ID |

## 3. 前端交互流程

1.  **触发时机**: 
    *   当用户在 `GoodsDialog.vue` 中修改“商品分类” (`categoryIds`) 时。
    *   当编辑已有商品且回显了分类 ID 时。

2.  **请求数据**:
    *   前端监听 `categoryIds` 的变化。
    *   获取选中的第三级分类 ID (即 `categoryIds[2]` 或 `productType3Id`)。
    *   调用 `/Specification/findByProductTypeId` 接口，传入该 ID。

3.  **渲染界面**:
    *   前端接收到 `data` 数组。
    *   遍历数组，为每个规格生成一个选择区域。
    *   **建议组件**: 使用 `el-checkbox-group` 展示每个规格的 `options`。
    *   **数据绑定**: 前端需要维护一个选中的规格状态，例如：
        ```javascript
        // 选中的规格结构示例
        const selectedSpecs = ref([
          {
            specName: "颜色",
            options: ["红色", "蓝色"] // 或者存 ID
          }
        ])
        ```

4.  **SKU 生成 (后续规划)**:
    *   根据用户勾选的规格选项，计算笛卡尔积，生成 SKU 表格（价格、库存等）。

## 4. 待确认事项
*   后端是否已存在类似的接口？如果没有，需后端开发新增。
*   现有的 `Specification` 表结构是否支持上述查询？(根据 `SpecificationList.vue` 推测是支持的，因为列表里有 `productTypeName`)。
