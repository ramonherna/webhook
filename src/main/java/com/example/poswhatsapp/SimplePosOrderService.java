package com.example.poswhatsapp;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Minimal "POS" conversation engine for demos:
 * - Creates a draft order per phone (wa_id)
 * - Simple state machine: ASK_ITEM -> ASK_TYPE -> CONFIRM
 *
 * Replace with DB-backed model + real NLP/menu.
 */
@Service
public class SimplePosOrderService {

  enum State { ASK_ITEM, ASK_TYPE, CONFIRM, DONE }

  record OrderDraft(State state, String item, String type) {}

  private final Map<String, OrderDraft> drafts = new ConcurrentHashMap<>();

  public String handleInbound(String waId, String inboundText) {
    var t = inboundText.trim();

    var current = drafts.getOrDefault(waId, new OrderDraft(State.ASK_ITEM, null, null));

    return switch (current.state) {
      case ASK_ITEM -> {
        // store item
        drafts.put(waId, new OrderDraft(State.ASK_TYPE, t, null));
        yield "Perfecto 👍\n¿Es 1) pickup o 2) delivery? Responde 1 o 2.";
      }
      case ASK_TYPE -> {
        String type = "1".equals(t) ? "pickup" : "2".equals(t) ? "delivery" : null;
        if (type == null) yield "No entendí 😅. Responde 1 (pickup) o 2 (delivery).";
        var next = new OrderDraft(State.CONFIRM, current.item, type);
        drafts.put(waId, next);
        yield "Resumen:\n- Pedido: " + next.item + "\n- Tipo: " + next.type +
            "\n\n¿Confirmas? Responde SI o NO.";
      }
      case CONFIRM -> {
        if (t.equalsIgnoreCase("SI") || t.equalsIgnoreCase("SÍ")) {
          drafts.put(waId, new OrderDraft(State.DONE, current.item, current.type));
          yield "Listo ✅ Tu orden quedó confirmada. En breve te avisamos el tiempo estimado.";
        } else if (t.equalsIgnoreCase("NO")) {
          drafts.remove(waId);
          yield "Ok, cancelado 🙌. Dime de nuevo qué te gustaría pedir.";
        } else {
          yield "Responde SI o NO, porfa 🙂";
        }
      }
      case DONE -> "Tu orden ya está confirmada ✅. Si quieres otra, escribe 'nuevo pedido'.";
    };
  }
}