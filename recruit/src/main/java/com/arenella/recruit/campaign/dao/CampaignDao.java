package com.arenella.recruit.campaign.dao;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import com.arenella.recruit.campaigns.beans.Campaign;
import com.arenella.recruit.campaigns.beans.CandidateGroup;
import com.arenella.recruit.campaigns.beans.CandidateGroup.Group;
import com.arenella.recruit.campaigns.entities.CampaignEntity;

/**
* Repository for Campaign's 
*/
@Repository
public interface CampaignDao extends ListCrudRepository<CampaignEntity, UUID>{

	@Query("SELECT c FROM CampaignEntity c JOIN c.participations p where p.contactId = :userId")
	Set<CampaignEntity> fetchCampaignsWhereUserIsParticipant(String userId);
	
	@Query("SELECT c FROM CampaignEntity c JOIN c.candidates cc where cc.id = :candidateId")
	Set<CampaignEntity> fetchCampaignEntitiesForCandidate(String candidateId);
	
	/**
	* Returns Campaigns in which the User is a Participant. Only the basic information 
	* is loaded.
	* @param userId - Id of the User to fetch Campaigns for
	* @return Campaigns in which the user is a Participant
	*/
	default Set<Campaign> fetchCampaignsForUser(String userId) {
		return this.fetchCampaignsWhereUserIsParticipant(userId).stream().map(CampaignEntity::fromEntityLazy).collect(Collectors.toCollection(LinkedHashSet::new));
	}
	
	/**
	* Returns a Campaign based upon its Id
	* @param campaignId - Id of the Campaign to retrieve
	* @return Campaign if present
	*/
	default Optional<Campaign> fetchCampaign(UUID campaignId) {
		return this.findById(campaignId).map(CampaignEntity::fromEntity);
	}
	
	default Optional<Campaign> fetchCampaignReadOnly(UUID campaignId) {
		return this.findById(campaignId).map(CampaignEntity::fromEntityReadOnly);
	}
	
	/**
	* Saves a Campaign
	* @param campaign - Campaign to be persisted
	*/
	@Modifying
	default void saveCampaign(Campaign campaign) {
		this.save(CampaignEntity.toEntity(campaign));
	}
	
	/**
	* Returns Campaigns in which the Candidates one of the associated Candidates
	* @param candidateId - Id of the Candidate
	* @return Associated Campaigns
	*/
	default Set<Campaign> fetchCampaignsForCandidate(String candidateId) {
		return this.fetchCampaignEntitiesForCandidate(candidateId).stream().map(CampaignEntity::fromEntity).collect(Collectors.toSet());
	}

	default Set<CandidateGroup> wtf() {
		
		Set<CandidateGroup> groups = new HashSet<>();
		
		this.findAll().stream().forEach(campaignEntity -> {
			
			this.fetchCampaign(campaignEntity.getId()).ifPresent(campaign -> {
				
				campaign.getCandidates().stream().forEach(candidate -> {
					groups.add(CandidateGroup.builder().campaignId(campaign.getId()).candidateId(candidate.getId()).id(UUID.randomUUID()).group(Group.GROUP0).build());
				});
				
				campaign.getRoles().stream().forEach(role -> {
					role.getCandidates().stream().forEach(candidate -> {
						groups.add(CandidateGroup.builder().campaignId(campaign.getId()).candidateId(candidate.getId()).id(UUID.randomUUID()).roleId(role.getId()).group(Group.GROUP0).build());
				
					});
				});
				
			});
			
			
		});
		
		return groups;

	}
	
}
