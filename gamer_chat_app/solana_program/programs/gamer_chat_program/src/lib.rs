use anchor_lang::prelude::*;
use anchor_spl::{
    associated_token::AssociatedToken,
    token::{self, Mint, Token, TokenAccount, MintTo, Transfer},
};
use mpl_token_metadata::{
    pda::{find_master_edition_account, find_metadata_account},
    state::{DataV2, Creator},
    instruction::{create_metadata_accounts_v3, create_master_edition_v3},
};
use anchor_lang::solana_program::program::invoke;

declare_id!("Fg6PaFpoGXkYsidMpWTK6W2BeZ7FEfcYkg476zPFsLnS");

#[program]
pub mod gamer_chat_program {
    use super::*;

    // This instruction allows a user to "purchase" an effect, which is an NFT.
    // In a real app, this would also involve a payment transfer, but for the MVP,
    // we are just handling the minting of the NFT to the user's wallet.
    pub fn purchase_effect(
        ctx: Context<PurchaseEffect>,
        nft_name: String,
        nft_symbol: String,
        nft_uri: String,
    ) -> Result<()> {
        // 1. Mint the token to the user's associated token account
        msg!("Minting token to user's wallet");
        let cpi_accounts = MintTo {
            mint: ctx.accounts.mint.to_account_info(),
            to: ctx.accounts.token_account.to_account_info(),
            authority: ctx.accounts.payer.to_account_info(),
        };
        let cpi_program = ctx.accounts.token_program.to_account_info();
        let cpi_ctx = CpiContext::new(cpi_program, cpi_accounts);
        token::mint_to(cpi_ctx, 1)?;

        // 2. Create the metadata account for the NFT
        msg!("Creating metadata account");
        let creator = vec![
            Creator {
                address: ctx.accounts.payer.key(),
                verified: true,
                share: 100,
            },
        ];
        let data = DataV2 {
            name: nft_name,
            symbol: nft_symbol,
            uri: nft_uri,
            seller_fee_basis_points: 0,
            creators: Some(creator),
            collection: None,
            uses: None,
        };

        let create_metadata_ix = create_metadata_accounts_v3(
            ctx.accounts.token_metadata_program.key(),
            ctx.accounts.metadata.key(),
            ctx.accounts.mint.key(),
            ctx.accounts.payer.key(),
            ctx.accounts.payer.key(),
            ctx.accounts.payer.key(),
            data.name,
            data.symbol,
            data.uri,
            data.creators,
            data.seller_fee_basis_points,
            true,
            true,
            None,
            None,
            None,
        );

        invoke(
            &create_metadata_ix,
            &[
                ctx.accounts.metadata.to_account_info(),
                ctx.accounts.mint.to_account_info(),
                ctx.accounts.payer.to_account_info(),
                ctx.accounts.token_metadata_program.to_account_info(),
                ctx.accounts.rent.to_account_info(),
            ],
        )?;

        // 3. Create the master edition account to make it a non-fungible token (NFT)
        msg!("Creating master edition account");
        let create_master_edition_ix = create_master_edition_v3(
            ctx.accounts.token_metadata_program.key(),
            ctx.accounts.master_edition.key(),
            ctx.accounts.mint.key(),
            ctx.accounts.payer.key(),
            ctx.accounts.payer.key(),
            ctx.accounts.metadata.key(),
            ctx.accounts.payer.key(),
            Some(0),
        );

        invoke(
            &create_master_edition_ix,
            &[
                ctx.accounts.master_edition.to_account_info(),
                ctx.accounts.metadata.to_account_info(),
                ctx.accounts.mint.to_account_info(),
                ctx.accounts.payer.to_account_info(),
                ctx.accounts.token_metadata_program.to_account_info(),
                ctx.accounts.rent.to_account_info(),
            ],
        )?;

        Ok(())
    }
}

#[derive(Accounts)]
pub struct PurchaseEffect<'info> {
    #[account(mut)]
    pub payer: Signer<'info>,

    // The new mint account for the NFT
    #[account(
        init,
        payer = payer,
        mint::decimals = 0,
        mint::authority = payer,
        mint::freeze_authority = payer
    )]
    pub mint: Account<'info, Mint>,

    // The user's associated token account for this new mint
    #[account(
        init_if_needed,
        payer = payer,
        associated_token::mint = mint,
        associated_token::authority = payer
    )]
    pub token_account: Account<'info, TokenAccount>,

    // The metadata account for the NFT, derived from the mint
    /// CHECK: This is not dangerous because we are creating this account
    #[account(
        mut,
        address = find_metadata_account(&mint.key()).0,
    )]
    pub metadata: UncheckedAccount<'info>,

    // The master edition account for the NFT, derived from the mint
    /// CHECK: This is not dangerous because we are creating this account
    #[account(
        mut,
        address = find_master_edition_account(&mint.key()).0,
    )]
    pub master_edition: UncheckedAccount<'info>,

    // Required Solana programs
    pub token_program: Program<'info, Token>,
    pub associated_token_program: Program<'info, AssociatedToken>,
    pub system_program: Program<'info, System>,
    pub rent: Sysvar<'info, Rent>,
    /// CHECK: This is the official Metaplex token metadata program
    #[account(
        address = mpl_token_metadata::ID
    )]
    pub token_metadata_program: UncheckedAccount<'info>,
}
