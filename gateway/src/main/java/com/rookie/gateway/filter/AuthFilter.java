package com.rookie.gateway.filter;

import com.rookie.commoncore.utils.ServletUtil;
import com.rookie.commoncore.utils.StringUtil;
import com.rookie.commondomain.constants.SecurityConstants;
import com.rookie.commondomain.constants.TokenConstants;
import com.rookie.commondomain.domain.ResultCode;
import com.rookie.commonredis.service.RedisService;
import com.rookie.commonsecurity.utils.JwtUtil;
import com.rookie.gateway.config.IgnoreWhiteProperties;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关鉴权
 */
@Component
@Slf4j
public class AuthFilter implements GlobalFilter, Ordered {

    /**
     * 白名单配置类
     */
    @Autowired
    private IgnoreWhiteProperties ignoreWhiteProperties;

    /**
     * 缓存服务类
     */
    @Autowired
    private RedisService redisService;

    /**
     * 过滤逻辑
     * POST /admin/sys_user/login/password
     *   ↓ GlobalFilter 链（AuthFilter 最先，order=-200）
     * ① 取 request，url = /admin/sys_user/login/password
     * ② StringUtil.matches(url, whites) 命中白名单 → 直接 chain.filter() 放行，后面全跳过
     *   ↓ 未命中，继续鉴权
     * ③ getToken()：取 Authorization 头，去掉 "Bearer " 前缀
     *    空 → 401 / TOKEN_EMPTY(401000)
     * ④ JwtUtil.parseToken(token) 验签 + 解析出 Claims
     * ⑤ userKey = claims.user_key（一个 UUID）
     *    Redis 里有没有 logintoken:<userKey>？没有 → 401 / LOGIN_STATUS_OVERTIME(401003)
     * ⑥ 从 Claims 取 user_id / username / user_from，缺 → 401 / TOKEN_CHECK_FAILED(401004)
     * ⑦ 把这些值写成请求头：user_key、user_id、username、user_from（值做 URLEncode）
     * ⑧ chain.filter(exchange.mutate().request(...).build()) 继续走路由 → 转发到 bite-admin
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 1 获取请求
        ServerHttpRequest request = exchange.getRequest();

        // 2 获取请求路由
        String url = request.getURI().getPath();
        if (StringUtil.matches(url, ignoreWhiteProperties.getWhites())) {
            return chain.filter(exchange);
        }

        // 3 获取令牌
        String token = getToken(request);//"Bearer " + JWT

        if (StringUtils.isEmpty(token)) {
            return unauthorizedResponse(exchange, ResultCode.TOKEN_EMPTY);
        }

        // 4 根据令牌获取有效信息
        Claims claims;

        /**
         * {
         *    "user_key": "3238c364-1ae0-4686-a81a-9b722cfb033e",   ← UUID，登录时 UUID.randomUUID().toString()
         *    "user_id":   10000001,                                ← sys_user.id
         *    "username":  "admin",                                 ← sys_user.nick_name
         *    "user_from": "sys"                                    ← 端标识，B 端固定 "sys"
         *  }
         */
        claims = JwtUtil.parseToken(token);
        if (claims == null) {
            return unauthorizedResponse(exchange, ResultCode.TOKEN_INVALID);
        }
        // 5 获取缓存中的key
        String userKey = JwtUtil.getUserKey(token);//UUID
        boolean isLogin = redisService.hasKey(getTokenKey(userKey));
        if (!isLogin) {
            return unauthorizedResponse(exchange, ResultCode.LOGIN_STATUS_OVERTIME);
        }

        // 6 获取用户数据信息
        String userId = JwtUtil.getUserId(claims);
        String userName = JwtUtil.getUserName(claims);
        String userFrom = JwtUtil.getUserFrom(claims);
        if (StringUtils.isEmpty(userId) || StringUtils.isEmpty(userName)) {
            return unauthorizedResponse(exchange, ResultCode.TOKEN_CHECK_FAILED);
        }

        // 7 设置用户信息到请求,`mutate()` 是 Spring 6 的 WebFlux 提供的一个方法，用于**基于当前只读对象复制出一份可修改的副本**，它本身不是 “修改对象” 的含义。底层使用的就是建造者模式（Builder）
        ServerHttpRequest.Builder mutate = request.mutate();
        addHeader(mutate, SecurityConstants.USER_KEY, userKey);
        addHeader(mutate, SecurityConstants.USER_ID, userId);
        addHeader(mutate, SecurityConstants.USERNAME, userName);
        addHeader(mutate, SecurityConstants.USER_FROM, userFrom);

        // 8 加上header信息之后继续执行
        /**
         * exchange.mutate()                 // ① 复制当前 exchange
         *         .request(mutate.build())  // ② 把新 request 塞进去，替换掉旧的
         *         .build()                  // ③ 产出新 exchange
         * 外面再 chain.filter(新 exchange) ④ 继续往下走
         */
        return chain.filter(exchange.mutate().request(mutate.build()).build());
    }

    /**
     * 根据http请求获取token
     * @param request 请求
     * @return token令牌
     */
    private String getToken(ServerHttpRequest request) {
        String token = request.getHeaders().getFirst(SecurityConstants.AUTHENTICATION);
        // 裁剪令牌前缀
        if (StringUtils.isNotEmpty(token) && token.startsWith(TokenConstants.PREFIX)) {
            token = token.replaceFirst(TokenConstants.PREFIX, "");
        }
        return token;
    }
    /**
     * 获取缓存key
     * @param token token信息
     * @return tokenKey
     */
    private String getTokenKey(String token) {
        return TokenConstants.LOGIN_TOKEN_KEY + token;
    }

    /**
     * 未授权返回
     * @param exchange ServerWebExchange
     * @param resultCode 结果码
     * @return void
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, ResultCode resultCode) {
        log.error("[鉴权处理异常]请求路径:{}", exchange.getRequest().getPath());
        int retCode = Integer.parseInt(String.valueOf(resultCode.getCode()).substring(0, 3));
        return ServletUtil.webFluxResponseWriter(exchange.getResponse(), HttpStatus.valueOf(retCode), resultCode.getMsg(), resultCode.getCode());
    }
    /**
     * 添加header
     * @param mutate 请求
     * @param name key
     * @param value 值
     */
    private void addHeader(ServerHttpRequest.Builder mutate, String name, Object value) {
        if (value == null) return;
        String valueStr = value.toString();
        String valueEncode = ServletUtil.urlEncode(valueStr);
        mutate.header(name, valueEncode);
    }

    /**
     * 执行顺序
     * @return 顺序编号
     */
    @Override
    public int getOrder() {
        return -200;
    }
}
