package com.soapservice.stripernd.controller;

import com.soapservice.stripernd.dto.RequestDTO;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin("*")
public class StripeController {
    private final String STRIPE_KEY = "testKey";
    private final String BASE_URL = "https://api.stripe.com/v1/";

    @PostMapping("/create-payment-intent") //checkout form, Payment Intents API
    ResponseEntity<String> getClientSecret(@RequestBody RequestDTO requestDTO) throws StripeException {
        Stripe.apiKey = STRIPE_KEY;
        PaymentIntentCreateParams params =
                PaymentIntentCreateParams.builder()
                        .setAmount(requestDTO.getAmount())
                        .setCurrency("gbp")
                        // In the latest version of the API, specifying the `automatic_payment_methods` parameter is optional because Stripe enables its functionality by default.
                        .setAutomaticPaymentMethods(
                                PaymentIntentCreateParams.AutomaticPaymentMethods
                                        .builder()
                                        .setEnabled(true)
                                        .build()
                        )
                        .build();

        // Create a PaymentIntent with the order amount and currency
        PaymentIntent paymentIntent = PaymentIntent.create(params);
        String id = paymentIntent.getId();
        return new ResponseEntity<>(paymentIntent.getClientSecret(), HttpStatus.OK);
    }

    @GetMapping("/session-status")
    public ResponseEntity<Map<String, String>> getSessionStatus(
            @RequestParam("session_id") String sessionId
    ) {
        System.out.println(sessionId);
        try {
            Session session = Session.retrieve(sessionId);

            Map<String, String> response = new HashMap<>();
            response.put("status", session.getStatus());
            response.put(
                    "customer_email",
                    session.getCustomerDetails() != null
                            ? session.getCustomerDetails().getEmail()
                            : null
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping(value = "/create-stripe-hosted-checkout-session") //stripe hosted, Checkout Sessions API
    public void stripeHostedCheckoutSession(@RequestParam("amount") Long amount,HttpServletResponse response) throws StripeException {
        SessionCreateParams params =
                SessionCreateParams.builder()
                        .setMode(SessionCreateParams.Mode.PAYMENT)
                        .setSuccessUrl("http://localhost:5173/" + "complete")
                        .addLineItem(
                                SessionCreateParams.LineItem.builder()
                                        .setQuantity(1L)
                                        .setPriceData(
                                                SessionCreateParams.LineItem.PriceData.builder()
                                                        .setCurrency("gbp")
                                                        .setUnitAmount(amount)
                                                        .setProductData(
                                                                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                        .setName("Product name")
                                                                        .setDescription("Test description")
                                                                        .build())
                                                        .build())
                                        .build())
                        .build();

        Session session = Session.create(params);

        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", session.getUrl());
    }

    //checkout sessions for custom integration
    @PostMapping(value = "/create-custom-checkout-session",
            consumes = "application/json",
            produces = "application/json")
    ResponseEntity<Map<String, String>> createCheckoutSession(@RequestBody RequestDTO requestDTO) throws StripeException {
        Stripe.apiKey = STRIPE_KEY;
        SessionCreateParams params =
                SessionCreateParams.builder()
                        .setUiMode(SessionCreateParams.UiMode.CUSTOM)
                        .setMode(SessionCreateParams.Mode.PAYMENT)
                        .setReturnUrl("http://localhost:5173/" + "complete")
                        .addLineItem(
                                SessionCreateParams.LineItem.builder()
                                        .setQuantity(1L)
                                        .setPriceData(
                                                SessionCreateParams.LineItem.PriceData.builder()
                                                        .setCurrency("gbp")
                                                        .setUnitAmount(requestDTO.getAmount())
                                                        .setProductData(
                                                                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                        .setName("Product name")
                                                                        .setDescription("Test description")
                                                                        .build())
                                                        .build())
                                        .build())
                        .build();
        Session session = Session.create(params);

        Map<String, String> response = new HashMap<>();
        response.put("clientSecret", session.getClientSecret());
        return ResponseEntity.ok(response);
    }

    //hosted with embedded form
    @PostMapping(value = "/create-embedded-checkout-session",
            consumes = "application/json",
            produces = "application/json")
    ResponseEntity<Map<String, String>> createCheckoutSessionForEmbeddedForm(@RequestBody RequestDTO requestDTO) throws StripeException {
        Stripe.apiKey = STRIPE_KEY;
        System.out.println(requestDTO.getAmount());
        SessionCreateParams params =
                SessionCreateParams.builder()
                        .setUiMode(SessionCreateParams.UiMode.EMBEDDED)
                        .setMode(SessionCreateParams.Mode.PAYMENT)
                        .setReturnUrl("http://localhost:5173/" + "complete")
                        .addLineItem(
                                SessionCreateParams.LineItem.builder()
                                        .setQuantity(1L)
                                        .setPriceData(
                                SessionCreateParams.LineItem.PriceData.builder()
                                        .setCurrency("gbp")
                                        .setUnitAmount(requestDTO.getAmount())
                                        .setProductData(
                                                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                        .setName("Product name")
                                                        .setDescription("Test description")
                                                        .build())
                                        .build())
                                        .build())
                        .build();
        Session session = Session.create(params);

        Map<String, String> response = new HashMap<>();
        response.put("clientSecret", session.getClientSecret());
        return ResponseEntity.ok(response);
    }


}
