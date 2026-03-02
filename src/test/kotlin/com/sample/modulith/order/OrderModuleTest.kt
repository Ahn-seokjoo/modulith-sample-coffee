package com.sample.modulith.order

import com.sample.modulith.events.OrderEvent
import com.sample.modulith.events.PaymentCompletedEvent
import com.sample.modulith.order.internal.OrderRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.repository.findByIdOrNull
import org.springframework.modulith.test.ApplicationModuleTest
import org.springframework.modulith.test.Scenario

// ALL_DEPENDENCIES: order가 의존하는 payment, inventory 모듈까지 함께 로드
// STANDALONE이면 InventoryService Bean이 없어서 OrderService 초기화 실패
@ApplicationModuleTest(mode = ApplicationModuleTest.BootstrapMode.ALL_DEPENDENCIES)
class OrderModuleTest(
    @Autowired private val orderService: OrderService,
    @Autowired private val orderRepository: OrderRepository,
) {

    /**
     * 검증 대상 TX 경계:
     * order() → @Transactional TX 시작 → DB 저장 → TX 커밋
     *                                                    ↓ (커밋 이후)
     *                                         event_publications 기록
     *                                                    ↓
     *                               OrderEvent 리스너 REQUIRES_NEW TX로 실행
     *
     * TX 커밋 전에 리스너가 실행되면 이 테스트가 타임아웃으로 실패함
     */
    @Test
    fun `주문 생성 시 OrderEvent가 TX 커밋 후 발행된다`(scenario: Scenario) {
        scenario
            .stimulate { orderService.order(listOf(MenuItem.AMERICANO)) }
            .andWaitForEventOfType(OrderEvent::class.java)
            .toArriveAndVerify { event ->
                assertThat(event.orderId).isPositive()
                assertThat(event.totalPrice).isEqualTo(1000L)
                assertThat(event.menuItem).hasSize(1)
            }
    }

    /**
     * 검증 대상 TX 경계:
     * PaymentCompletedEvent 발행 (별도 TX)
     *          ↓
     * OrderPaymentHandler.handle() → REQUIRES_NEW TX → order.markAsPaid() → TX 커밋
     *
     * @ApplicationModuleListener이므로 비동기 실행, andWaitForStateChange로 Awaitility 폴링
     */
    @Test
    fun `결제 완료 이벤트 수신 시 주문 상태가 PAID로 전이된다`(scenario: Scenario) {
        // PAYMENT_PENDING 상태의 주문 생성 (order() 내부에서 OrderEvent 발행됨)
        val orderId = orderService.order(listOf(MenuItem.LATTE)).orderId

        scenario
            .publish(PaymentCompletedEvent(orderId = orderId, paymentId = 1L, amount = 1500L))
            .andWaitForStateChange<OrderStatus> {
                // nullable 타입은 Java Supplier<S>에서 S 추론 실패 → non-null 기본값으로 반환
                orderRepository.findByIdOrNull(orderId)?.status ?: OrderStatus.PAYMENT_PENDING
            }
            .andVerify { status: OrderStatus ->
                assertThat(status).isEqualTo(OrderStatus.PAID)
            }
    }
}
