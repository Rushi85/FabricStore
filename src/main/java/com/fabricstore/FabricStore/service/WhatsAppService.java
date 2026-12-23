package com.fabricstore.FabricStore.service;

import com.fabricstore.FabricStore.domain.MessageLog;
import com.fabricstore.FabricStore.repo.MessageLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.List;

/**
 * Sends WhatsApp messages through Twilio's Messages API. Without Twilio settings every
 * message is still recorded in the message log with status NOT_CONFIGURED.
 */
@Service
public class WhatsAppService {

	private static final Logger log = LoggerFactory.getLogger(WhatsAppService.class);

	private final MessageLogRepository logRepository;
	private final StoreSettings settings;
	private final String accountSid;
	private final String authToken;
	private final String fromNumber;
	private final RestClient restClient;

	public WhatsAppService(MessageLogRepository logRepository, StoreSettings settings,
			@Value("${app.whatsapp.twilio.account-sid}") String accountSid,
			@Value("${app.whatsapp.twilio.auth-token}") String authToken,
			@Value("${app.whatsapp.twilio.from-number}") String fromNumber) {
		this.logRepository = logRepository;
		this.settings = settings;
		this.accountSid = accountSid;
		this.authToken = authToken;
		this.fromNumber = fromNumber;
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Duration.ofSeconds(5));
		factory.setReadTimeout(Duration.ofSeconds(10));
		this.restClient = RestClient.builder()
				.baseUrl("https://api.twilio.com/2010-04-01")
				.requestFactory(factory)
				.build();
	}

	public boolean isConfigured() {
		return !accountSid.isBlank() && !authToken.isBlank() && !fromNumber.isBlank();
	}

	/** Turns "98765 43210" into "+919876543210" using the default country code. */
	public String normalize(String phone) {
		if (phone == null) {
			return "";
		}
		String digits = phone.replaceAll("[^0-9+]", "");
		if (digits.startsWith("+")) {
			return digits;
		}
		if (digits.startsWith("00")) {
			return "+" + digits.substring(2);
		}
		if (digits.startsWith("0")) {
			digits = digits.substring(1);
		}
		return settings.getDefaultCountryCode() + digits;
	}

	/** Sends in the background so a slow network never holds up billing. */
	@Async
	public void sendLater(String phone, String body) {
		send(phone, body);
	}

	public MessageLog send(String phone, String body) {
		MessageLog entry = new MessageLog();
		entry.setRecipient(normalize(phone));
		entry.setBody(body.length() > 2000 ? body.substring(0, 2000) : body);

		if (entry.getRecipient().length() < 8) {
			entry.setStatus(MessageLog.Status.FAILED);
			entry.setDetail("Invalid phone number: " + phone);
		}
		else if (!isConfigured()) {
			entry.setStatus(MessageLog.Status.NOT_CONFIGURED);
			entry.setDetail("Twilio is not configured; message recorded only.");
		}
		else {
			try {
				MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
				String from = fromNumber.startsWith("whatsapp:") ? fromNumber : "whatsapp:" + normalize(fromNumber);
				form.add("From", from);
				form.add("To", "whatsapp:" + entry.getRecipient());
				form.add("Body", entry.getBody());
				String response = restClient.post()
						.uri("/Accounts/{sid}/Messages.json", accountSid)
						.headers(h -> h.setBasicAuth(accountSid, authToken))
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.body(form)
						.retrieve()
						.body(String.class);
				entry.setStatus(MessageLog.Status.SENT);
				entry.setDetail(response != null && response.length() > 1000 ? response.substring(0, 1000) : response);
			}
			catch (RestClientResponseException ex) {
				entry.setStatus(MessageLog.Status.FAILED);
				entry.setDetail(trim("Twilio " + ex.getStatusCode().value() + ": " + ex.getResponseBodyAsString()));
			}
			catch (Exception ex) {
				entry.setStatus(MessageLog.Status.FAILED);
				entry.setDetail(trim(ex.getClass().getSimpleName() + ": " + ex.getMessage()));
			}
		}
		if (entry.getStatus() == MessageLog.Status.FAILED) {
			log.warn("WhatsApp to {} failed: {}", entry.getRecipient(), entry.getDetail());
		}
		return logRepository.save(entry);
	}

	public List<MessageLog> latest() {
		return logRepository.findTop200ByOrderByCreatedAtDesc();
	}

	private static String trim(String s) {
		return s.length() > 1000 ? s.substring(0, 1000) : s;
	}
}
