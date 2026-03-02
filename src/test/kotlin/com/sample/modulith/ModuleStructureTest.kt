package com.sample.modulith

import org.junit.jupiter.api.Test
import org.springframework.modulith.core.ApplicationModules

class ModuleStructureTest {

    private val modules = ApplicationModules.of(ModulithApplication::class.java)

    @Test
    fun `모듈 의존성 경계 위반이 없어야 한다`() {
        // allowedDependencies 선언을 벗어난 참조가 있으면 여기서 터짐
        // - order → payment (event 패키지 제외) 참조 시 실패
        // - inventory → order (event 패키지 제외) 참조 시 실패
        modules.verify()
    }

    @Test
    fun `모듈 구조를 출력한다`() {
        // 실제 모듈 경계와 허용 의존성을 콘솔에서 확인
        modules.forEach { println(it) }
    }
}
