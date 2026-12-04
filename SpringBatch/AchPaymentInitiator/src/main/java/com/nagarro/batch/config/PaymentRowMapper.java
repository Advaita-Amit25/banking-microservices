package com.nagarro.batch.config;

import com.nagarro.batch.dto.ACHPaymentDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PaymentRowMapper implements RowMapper<ACHPaymentDto> {
    @Override
    public ACHPaymentDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        ACHPaymentDto achPaymentDTO = new ACHPaymentDto();
        achPaymentDTO.setFromAccountNumber(rs.getString("fromAccountNumber"));
        achPaymentDTO.setToAccountNumber(rs.getString("toAccountNumber"));
        achPaymentDTO.setFromRoutingNumber(rs.getString("fromRoutingNumber"));
        achPaymentDTO.setToRoutingNumber(rs.getString("toRoutingNumber"));
        achPaymentDTO.setAmount(rs.getDouble("amount"));
        achPaymentDTO.setId(rs.getInt("id"));
        achPaymentDTO.setPaymentRefId(rs.getInt("payment_ref_id"));
        return achPaymentDTO;
    }
}
