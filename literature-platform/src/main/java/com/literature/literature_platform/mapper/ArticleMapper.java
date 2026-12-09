package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Article;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.time.LocalDate;
import java.util.Map;

@Mapper
public interface ArticleMapper {

    @Insert("INSERT INTO sys_article(" +
            "title, subtitle, content, summary, cover_image, " +
            "author_id, author_name, category, tags, status, " +
            "visibility, price, is_original, source_url, " +
            "publish_time, create_time, " +
            "is_serial, serial_status, novel_type, " +
            "word_count, comment_count" +
            ") VALUES(" +
            "#{title}, #{subtitle}, #{content}, #{summary}, #{coverImage}, " +
            "#{authorId}, #{authorName}, #{category}, #{tags}, #{status}, " +
            "#{visibility}, #{price}, #{isOriginal}, #{sourceUrl}, " +
            "#{publishTime}, NOW(), " +
            "#{isSerial}, #{serialStatus}, #{novelType}, " +
            "#{wordCount}, #{commentCount}" +
            ")")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Article article);

    @Update("UPDATE sys_article SET title=#{title}, subtitle=#{subtitle}, content=#{content}, summary=#{summary}, " +
            "cover_image=#{coverImage}, category=#{category}, tags=#{tags}, visibility=#{visibility}, " +
            "price=#{price}, is_original=#{isOriginal}, source_url=#{sourceUrl}, " +
            "word_count=#{wordCount}, novel_type=#{novelType}, " +   // 🆕 补上 novel_type
            "update_time=NOW() " +
            "WHERE id=#{id} AND deleted=0")
    int update(Article article);

    @Update("UPDATE sys_article SET status=#{status}, update_time=NOW() WHERE id=#{id} AND deleted=0")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE sys_article SET deleted=1, update_time=NOW() WHERE id=#{id} AND deleted=0")
    int deleteById(@Param("id") Long id);

    /**
     * 恢复已逻辑删除的作品（回收站 → 正常）
     */
    @Update("UPDATE sys_article SET deleted=0, update_time=NOW() WHERE id=#{id} AND deleted=1")
    int restoreById(@Param("id") Long id);

    /**
     * 查询当前作者已删除的作品（回收站列表）
     */
    @Select("SELECT * FROM sys_article WHERE deleted=1 AND author_id=#{authorId} ORDER BY update_time DESC")
    @ResultMap("articleMap")
    List<Article> findDeletedByAuthorId(@Param("authorId") Long authorId);

    @Select("SELECT * FROM sys_article WHERE id=#{id} AND deleted=0")
    @Results(id = "articleMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "subtitle", column = "subtitle"),
            @Result(property = "content", column = "content"),
            @Result(property = "summary", column = "summary"),
            @Result(property = "coverImage", column = "cover_image"),
            @Result(property = "authorId", column = "author_id"),
            @Result(property = "authorName", column = "author_name"),
            @Result(property = "category", column = "category"),
            @Result(property = "tags", column = "tags"),
            @Result(property = "status", column = "status"),
            @Result(property = "rejectReason", column = "reject_reason"),
            @Result(property = "visibility", column = "visibility"),
            @Result(property = "price", column = "price"),
            @Result(property = "viewCount", column = "view_count"),
            @Result(property = "likeCount", column = "like_count"),
            @Result(property = "collectCount", column = "collect_count"),
            @Result(property = "commentCount", column = "comment_count"),
            @Result(property = "wordCount", column = "word_count"),
            @Result(property = "isOriginal", column = "is_original"),
            @Result(property = "sourceUrl", column = "source_url"),
            @Result(property = "publishTime", column = "publish_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "deleted", column = "deleted"),
            @Result(property = "isSerial", column = "is_serial"),
            @Result(property = "serialStatus", column = "serial_status"),
            @Result(property = "novelType", column = "novel_type"),  // 🆕 保留
            @Result(property = "withdrawType", column = "withdraw_type")
    })
    Article findById(@Param("id") Long id);

    /**
     * 按 ID 批量查询作品。
     * <p>用于收藏列表这类"先拿到一批 ID、再逐个查详情"的场景：
     * 循环里查库是典型的 N+1（收藏 30 篇就发 31 条 SQL），这里一次 IN 查完。
     * <p>返回顺序不保证与传入顺序一致，调用方需要保序时用 Map 重排。
     */
    @Select("<script>" +
            "SELECT * FROM sys_article WHERE deleted = 0 AND id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    @ResultMap("articleMap")
    List<Article> findByIds(@Param("ids") List<Long> ids);

    @Select("<script>" +
            "SELECT * FROM sys_article WHERE deleted=0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (title LIKE CONCAT('%', #{keyword}, '%') OR summary LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='category != null and category != \"\"'>AND category = #{category}</if>" +
            "<if test='novelType != null and novelType != \"\"'>AND novel_type = #{novelType}</if>" +
            "<if test='status != null'>AND status = #{status}</if>" +
            "<if test='visibility != null and visibility != \"\"'>AND visibility = #{visibility}</if>" +
            "<if test='authorId != null'>AND author_id = #{authorId}</if>" +
            "ORDER BY ${sortBy} ${sortOrder} " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    @ResultMap("articleMap")
    List<Article> findList(@Param("keyword") String keyword,
                           @Param("category") String category,
                           @Param("novelType") String novelType,
                           @Param("status") Integer status,
                           @Param("visibility") String visibility,
                           @Param("authorId") Long authorId,
                           @Param("sortBy") String sortBy,
                           @Param("sortOrder") String sortOrder,
                           @Param("offset") Integer offset,
                           @Param("pageSize") Integer pageSize);

    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_article WHERE deleted=0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (title LIKE CONCAT('%', #{keyword}, '%') OR summary LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='category != null and category != \"\"'>AND category = #{category}</if>" +
            "<if test='novelType != null and novelType != \"\"'>AND novel_type = #{novelType}</if>" +
            "<if test='status != null'>AND status = #{status}</if>" +
            "<if test='visibility != null and visibility != \"\"'>AND visibility = #{visibility}</if>" +
            "<if test='authorId != null'>AND author_id = #{authorId}</if>" +
            "</script>")
    Long countList(@Param("keyword") String keyword,
                   @Param("category") String category,
                   @Param("novelType") String novelType,
                   @Param("status") Integer status,
                   @Param("visibility") String visibility,
                   @Param("authorId") Long authorId);

    @Update("UPDATE sys_article SET view_count = view_count + 1 WHERE id=#{id}")
    int incrementViewCount(@Param("id") Long id);

    @Update("UPDATE sys_article SET visibility=#{visibility}, price=#{price}, update_time=NOW() " +
            "WHERE id=#{id} AND deleted=0")
    int updateVisibility(@Param("id") Long id,
                         @Param("visibility") String visibility,
                         @Param("price") java.math.BigDecimal price);

    @Update("UPDATE sys_article SET serial_status = #{serialStatus}, update_time = NOW() " +
            "WHERE id = #{id} AND deleted = 0")
    int updateSerialStatus(@Param("id") Long id, @Param("serialStatus") String serialStatus);

    @Update("UPDATE sys_article SET update_time = NOW() WHERE id = #{id} AND deleted = 0")
    int updateUpdateTime(@Param("id") Long id);

    @Update("UPDATE sys_article SET word_count = #{wordCount}, update_time = NOW() " +
            "WHERE id = #{id} AND deleted = 0")
    int updateWordCount(@Param("id") Long id, @Param("wordCount") Integer wordCount);

    @Update("UPDATE sys_article SET like_count = like_count + 1 WHERE id = #{articleId}")
    int incrementLikeCount(@Param("articleId") Long articleId);

    @Update("UPDATE sys_article SET like_count = like_count - 1 WHERE id = #{articleId} AND like_count > 0")
    int decrementLikeCount(@Param("articleId") Long articleId);

    @Update("UPDATE sys_article SET collect_count = collect_count + 1 WHERE id = #{articleId}")
    int incrementCollectCount(@Param("articleId") Long articleId);

    @Update("UPDATE sys_article SET collect_count = collect_count - 1 WHERE id = #{articleId} AND collect_count > 0")
    int decrementCollectCount(@Param("articleId") Long articleId);

    @Update("UPDATE sys_article SET comment_count = comment_count + 1 WHERE id = #{articleId}")
    int incrementCommentCount(@Param("articleId") Long articleId);

    @Update("UPDATE sys_article SET comment_count = comment_count - 1 WHERE id = #{articleId} AND comment_count > 0")
    int decrementCommentCount(@Param("articleId") Long articleId);

    @Select("SELECT * FROM sys_article ORDER BY create_time DESC")
    @ResultMap("articleMap")
    List<Article> findAllWithDeleted();

    @Select("<script>" +
            "SELECT * FROM sys_article WHERE deleted=0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (title LIKE CONCAT('%', #{keyword}, '%') OR author_name LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='category != null and category != \"\"'>AND category = #{category}</if>" +
            "<if test='novelType != null and novelType != \"\"'>AND novel_type = #{novelType}</if>" +
            "<if test='status != null'>AND status = #{status}</if>" +
            "ORDER BY id DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    @ResultMap("articleMap")
    List<Article> findByPageWithDeleted(@Param("offset") int offset,
                                        @Param("pageSize") int pageSize,
                                        @Param("keyword") String keyword,
                                        @Param("category") String category,
                                        @Param("novelType") String novelType,
                                        @Param("status") Integer status);

    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_article WHERE deleted=0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (title LIKE CONCAT('%', #{keyword}, '%') OR author_name LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='category != null and category != \"\"'>AND category = #{category}</if>" +
            "<if test='novelType != null and novelType != \"\"'>AND novel_type = #{novelType}</if>" +
            "<if test='status != null'>AND status = #{status}</if>" +
            "</script>")
    long countWithDeleted(@Param("keyword") String keyword,
                          @Param("category") String category,
                          @Param("novelType") String novelType,
                          @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM sys_article WHERE deleted = 0")
    Long countAll();

    @Select("SELECT COUNT(*) FROM sys_article WHERE DATE(create_time) = #{date} AND deleted = 0")
    Long countByDate(@Param("date") LocalDate date);

    @Select("SELECT IFNULL(SUM(view_count), 0) FROM sys_article WHERE deleted = 0")
    Long sumViewCount();

    @Select("SELECT " +
            "CASE status " +
            "  WHEN 0 THEN '草稿' " +
            "  WHEN 1 THEN '已发布' " +
            "  WHEN 2 THEN '已撤回' " +
            "  WHEN 3 THEN '审核中' " +
            "  WHEN 4 THEN '待编辑' " +
            "  ELSE '未知' " +
            "END as status_label, " +
            "COUNT(*) as count " +
            "FROM sys_article " +
            "WHERE deleted = 0 " +
            "GROUP BY status")
    List<Map<String, Object>> countByStatus();

    @Select("SELECT " +
            "IFNULL(category, '未分类') as category, " +
            "COUNT(*) as count " +
            "FROM sys_article " +
            "WHERE deleted = 0 " +
            "GROUP BY category " +
            "ORDER BY count DESC")
    List<Map<String, Object>> countByCategory();

    @Select("SELECT * FROM sys_article WHERE deleted = 0 AND status = 1 " +
            "ORDER BY (view_count * 1 + like_count * 3 + collect_count * 5) DESC " +
            "LIMIT #{limit}")
    List<Article> findHotArticles(@Param("limit") int limit);

    @Select("SELECT * FROM sys_article WHERE deleted = 0 AND status = 1 " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<Article> findLatestArticles(@Param("limit") int limit);

    @Update("UPDATE sys_article SET author_name = #{authorName} WHERE author_id = #{authorId}")
    int updateAuthorNameByAuthorId(@Param("authorId") Long authorId, @Param("authorName") String authorName);

    /**
     * 分类改名时级联更新作品表（E6 方案 A）：把 category 从旧名同步成新名
     */
    @Update("UPDATE sys_article SET category = #{newName} WHERE category = #{oldName} AND deleted = 0")
    int updateArticleCategory(@Param("oldName") String oldName, @Param("newName") String newName);

    @Update("UPDATE sys_article SET reject_reason = #{reason}, update_time = NOW() WHERE id = #{id}")
    int updateRejectReason(@Param("id") Long id, @Param("reason") String reason);

    @Select("<script>" +
            "SELECT * FROM sys_article WHERE deleted = 0 AND status = 1 " +
            "AND category IN " +
            "<foreach collection='categories' item='cat' open='(' separator=',' close=')'>" +
            "#{cat}" +
            "</foreach>" +
            " ORDER BY (view_count * 1 + like_count * 3 + collect_count * 5) DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<Article> findByCategories(@Param("categories") List<String> categories,
                                   @Param("limit") int limit);

    /**
     * 推荐候选集：全部已发布且公开的作品，按发布时间倒序取前 N 篇
     *
     * <p>候选量级与全站作品数同阶（当前几十篇），一次取回在内存中打分即可，
     * 比在数据库里拼加权表达式更易读、权重也好调整。</p>
     */
    @Select("SELECT * FROM sys_article WHERE deleted = 0 AND status = 1 " +
            "AND (visibility IS NULL OR visibility = 'PUBLIC') " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    @ResultMap("articleMap")
    List<Article> findRecommendCandidates(@Param("limit") int limit);

    /**
     * 用户互动过的作者：点赞与收藏过的作品的作者，按次数重复返回
     *
     * <p>返回重复值是有意为之——调用方用出现次数当作偏好强度，
     * 不必在 SQL 里做聚合再转换。</p>
     */
    @Select("SELECT a.author_id FROM sys_like l " +
            "INNER JOIN sys_article a ON l.article_id = a.id " +
            "WHERE l.user_id = #{userId} AND a.deleted = 0 " +
            "UNION ALL " +
            "SELECT a.author_id FROM sys_collect c " +
            "INNER JOIN sys_article a ON c.article_id = a.id " +
            "WHERE c.user_id = #{userId} AND a.deleted = 0")
    List<Long> findFavoriteAuthorIds(@Param("userId") Long userId);


    /**
     * 🆕 发布草稿时，更新发布时间
     */
    @Update("UPDATE sys_article SET publish_time = NOW(), update_time = NOW() WHERE id = #{id}")
    int updatePublishTime(@Param("id") Long id);

    /**
     * 🆕 更新下架来源
     */
    @Update("UPDATE sys_article SET withdraw_type = #{withdrawType}, update_time = NOW() WHERE id = #{id}")
    int updateWithdrawType(@Param("id") Long id, @Param("withdrawType") String withdrawType);
}