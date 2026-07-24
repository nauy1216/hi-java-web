# initdb

这里可以放初始化 SQL 文件，例如：

```sql
CREATE DATABASE demo DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;
```

注意：这些 SQL 只会在容器第一次初始化数据目录时执行。
