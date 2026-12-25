package io.github.noahhhx.toolleprechaun.inferno;

public enum ZukShieldDisplayMode
{
	OFF("Off", false, false),
	LIVE("Live (follow shield)", true, false),
	PREDICT("Predict", false, true),
	LIVEPLUSPREDICT("Live and Predict", true, true);

	private final String name;
	private final boolean live;
	private final boolean predict;

	ZukShieldDisplayMode(String name, boolean live, boolean predict)
	{
		this.name = name;
		this.live = live;
		this.predict = predict;
	}

	boolean showsLive()
	{
		return live;
	}

	boolean showsPrediction()
	{
		return predict;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
