package cse.hms.server.application;

import com.fasterxml.jackson.databind.JsonNode;

record UpdateByIdRequest(int id, JsonNode value) {}
