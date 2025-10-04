package upcareer.app.auth.request;

public class GoogleApiToken {
	private String access_token;
	private String id_token;

	public GoogleApiToken(String access_token, String id_token) {
		super();
		this.access_token = access_token;
		this.id_token = id_token;
	}

	public GoogleApiToken() {
		super();
	}

	public String getAccess_token() {
		return access_token;
	}

	public void setAccess_token(String access_token) {
		this.access_token = access_token;
	}

	public String getId_token() {
		return id_token;
	}

	public void setId_token(String id_token) {
		this.id_token = id_token;
	}
}
