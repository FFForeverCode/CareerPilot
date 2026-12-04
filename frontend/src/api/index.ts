/**
 * 前端 API 门面。
 * 默认调用 Spring Boot，显式开启假数据模式时使用 mockAdapter。
 */
export * as authApi from './modules/auth'
export * as profileApi from './modules/profile'
export * as assessmentApi from './modules/assessment'
export * as chatApi from './modules/chat'
export * as planApi from './modules/plan'
export * as directionApi from './modules/direction'
export * as adminApi from './modules/admin'
export * as teacherApi from './modules/teacher'
export * as metaApi from './modules/meta'
export type { ApiResult, LoginData, Role, UserInfo } from './types'
