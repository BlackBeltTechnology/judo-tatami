package hu.blackbelt.judo.tatami.asm2sdk;

import java.io.InputStream;

public class Asm2SDKBundleStreams {

	private final InputStream sdkBundleStream;
	private final InputStream internalBundleStream;

	private final InputStream bootstrapBundleStream;

	public Asm2SDKBundleStreams(InputStream sdkBundleStream, InputStream internalBundleStream, InputStream bootstrapBundleStream) {
		this.sdkBundleStream = sdkBundleStream;
		this.internalBundleStream = internalBundleStream;
		this.bootstrapBundleStream = bootstrapBundleStream;
	}

	public InputStream getSdkBundleStream() {
		return sdkBundleStream;
	}

	public InputStream getInternalBundleStream() {
		return internalBundleStream;
	}

	public InputStream getBootstrapBundleStream() {
		return bootstrapBundleStream;
	}

}
