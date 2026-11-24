package com.arenella.recruit.adapters.events;

import java.util.UUID;

/**
* Event for the creation of a new Listing 
*/
public record ListingAddedEvent(UUID listingId, String listingOwnerId) {

}
