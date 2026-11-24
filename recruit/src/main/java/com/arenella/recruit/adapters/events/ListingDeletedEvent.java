package com.arenella.recruit.adapters.events;

import java.util.UUID;

/**
* Event for the deletion of a Listing 
*/
public record ListingDeletedEvent(UUID listingId) {

}
