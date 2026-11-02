
/* © beyondRelations, LLC */

package rise.services;


import rise.Global;
import rise.beanAA9029;
import rise.beanMF4500;
import rise.handcode.USER_SEC;
import rise.jndi.SqlStr;
import rise.model.AA.AaFeature;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;


/** Cache of apaaFeature records, to avoid rereading them so often, at the risk of cache invalidation. */
public class FeatureCache
{

	private static final String cl = "r.s.fc.";
	public static FeatureCache find = new FeatureCache();
	private final beanAA9029 clFeatureAA9029;
	private final beanMF4500 clSiteFeatureMF4500;
	private final Map<String, Boolean> asBareId;
	private final Map<AaFeature, Boolean> asEnum;


	private FeatureCache(
	) {
		asBareId = new HashMap<>();
		asEnum = new HashMap<>();
		clFeatureAA9029 = new beanAA9029();
		clSiteFeatureMF4500 = new beanMF4500();
	}


	/** Whether this feature is enabled. */
	public boolean isEnabled(
			AaFeature featureId
	) {
		if ( asEnum.containsKey( featureId ) )
			return asEnum.get( featureId );

		boolean enabledNow = checkIfEnabled( featureId );
		asEnum.put( featureId, enabledNow );
		asBareId.put( featureId.getFeatureId(), enabledNow );
		return enabledNow;
	}


	/** Whether this feature is enabled. */
	public boolean isEnabled(
			String featureId
	) {
		if ( asBareId.containsKey( featureId ) )
			return asBareId.get( featureId );

		Boolean enabledNow = checkIfEnabled( featureId );

		asBareId.put( featureId, enabledNow );
		AaFeature asFeature = AaFeature.fromId( featureId );

		if ( asFeature != AaFeature.UNKNOWN )
			asEnum.put( asFeature, enabledNow );

		return enabledNow;
	}


	/** Invalidate the cache; refresh this feature from database. Presumably when saving a feature or site feature.
	@param featureId feature to invalidate */
	public void refresh(
			String featureId
	) {
		if ( ! asBareId.containsKey( featureId ) )
			isEnabled( featureId );
		else
		{
			asBareId.remove( featureId );
			AaFeature asFeature = AaFeature.fromId( featureId );
			if ( asFeature != AaFeature.UNKNOWN )
				asEnum.remove( asFeature );
			isEnabled( featureId );
		}
	}


	/** Invalidate the cache; refresh all values from database. */
	public void refreshAll(
	) {
		Collection<String> featureIds = new ArrayList<>( asBareId.size() );
		Collection<AaFeature> featureEnums = new ArrayList<>( asEnum.size() );
		featureIds.addAll( asBareId.keySet() );
		featureEnums.addAll( asEnum.keySet() );
		asBareId.clear();
		asEnum.clear();
		for ( String featureId : featureIds )
			isEnabled( featureId );
		for ( AaFeature featureId : featureEnums )
			isEnabled( featureId );
	}


	/** Checks whether this feature is enabled for the session site. */
	private boolean checkIfEnabled(
			AaFeature featureId
	) {
		return checkIfEnabled( featureId.getFeatureId() );
	}


	/** Checks whether this feature is enabled for the session site. */
	private boolean checkIfEnabled(
			String featureId
	) {
		if ( featureId == null || featureId.isEmpty() )
			return true; // ¶ treating blank feature as true to avoid checks in browserAll for each column

		AaFeature formalVersion = AaFeature.fromId( featureId );

		if ( formalVersion != AaFeature.UNKNOWN && formalVersion.hasPassphrase() )
		{
			if ( ! clFeatureAA9029.readData( featureId )
					|| ! formalVersion.passphraseHashCode().equals( USER_SEC.hashPassword(
							clFeatureAA9029.getPassphraseToEnable(),
							formalVersion.passphraseHashStyle().getMessageDigestName() ) ) )
				return false;
		}

		if ( clSiteFeatureMF4500.activeData
				&& clSiteFeatureMF4500.getSettingsId().equals( Global.settings.getSettingsId() )
				&& clSiteFeatureMF4500.getFeatureId().equals( featureId )
				&& clSiteFeatureMF4500.getIsEnabled() )
			return true;
			// ¶ our setting-feature or master's when our setting hasn't a copy
		else if ( clSiteFeatureMF4500.read( new SqlStr().trueExpression()
					.AND().equalQri( beanMF4500.snSettingsId, Global.settings.getSettingsId() )
					.AND().equalQri( beanMF4500.snFeatureId, featureId )
					.toString() )
				|| ( ! Global.settings.getSettingsId().equals( Global.MASTER_ID )
					&& clSiteFeatureMF4500.read( new SqlStr()
						.equalQri( beanMF4500.snSettingsId, Global.MASTER_ID )
						.AND().equalQri( beanMF4500.snFeatureId, featureId )
						.toString() ) ) )
		{
			return clSiteFeatureMF4500.getIsEnabled();
		}
		else
			return false;
	}


}





