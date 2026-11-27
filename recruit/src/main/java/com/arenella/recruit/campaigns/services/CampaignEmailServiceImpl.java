package com.arenella.recruit.campaigns.services;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.arenella.recruit.campaign.dao.CampaignDao;
import com.arenella.recruit.campaign.dao.CampaignEmailEntityDao;
import com.arenella.recruit.campaign.dao.RoleDao;
import com.arenella.recruit.campaigns.beans.Campaign;
import com.arenella.recruit.campaigns.beans.CampaignEmail;

/**
* Services for interacting with Campaign Email's 
*/
@Service
public class CampaignEmailServiceImpl implements CampaignEmailService{

	private final CampaignEmailEntityDao 	campaignEmailDao;
	private final CampaignDao				campaignDao;
	private final RoleDao					roleDao;
	private final CampaignAuthUtility		authUtility;
	
	/**
	* Constructor
	* @param campaignEmailDao - Repo for persisting / retrieving Campaigin Email's
	* @param authUtility	  - Utilities for determining if user can access Campaign/Role items
	*/
	public CampaignEmailServiceImpl(CampaignEmailEntityDao campaignEmailDao, CampaignDao campaignDao, RoleDao roleDao, CampaignAuthUtility authUtility) {
		this.campaignEmailDao 	= campaignEmailDao;
		this.campaignDao 		= campaignDao;
		this.roleDao			= roleDao;
		this.authUtility 		= authUtility;
	}
	
	/**
	* Refer to the CampaignEmailService interface for details 
	*/
	@Override
	public Set<CampaignEmail> fetchEmailsForCampaign(UUID campaignId, UUID roleId, String loggedInUserId) {
		
		this.authUtility.fetchAndValidateContactForCurrentUser(loggedInUserId);
		
		Campaign campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.authUtility.checkLoggedInUserIsParticipantForCampaignOrRole(campaign, roleId, loggedInUserId);
		
		if (Optional.ofNullable(roleId).isPresent()) {
			return this.campaignEmailDao.fetchEmailsForCampaign(campaignId).stream().filter(e -> e.getRoleId().isPresent() && e.getRoleId().get().equals(roleId)).collect(Collectors.toSet());
		} else {
			return this.campaignEmailDao.fetchEmailsForCampaign(campaignId);
		}
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void markEmailAsRead(UUID campaignId, UUID roleId, UUID emailId, String currentUser) {
		
		Campaign 	campaign;
		
		//0. Check user has access to Campaigns
		this.authUtility.fetchAndValidateContactForCurrentUser(currentUser);
		
		// 1. Check campaign exists
		campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		// 2. Check Role exists if Role level		
		if (Optional.ofNullable(roleId).isPresent()) {
			this.roleDao.fetchRoleById(roleId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_ROLE));
		}
		
		this.authUtility.checkLoggedInUserIsParticipantForCampaignOrRole(campaign, roleId, currentUser);
		
		CampaignEmail email = this.campaignEmailDao.fetchEmail(emailId).orElseThrow(()-> new IllegalArgumentException("UNKNOWN EMAIL"));
		
		this.campaignEmailDao.saveEmail( CampaignEmail.builder().from(email).readByAtLeastOneUser(true).build());  
		
	}

}