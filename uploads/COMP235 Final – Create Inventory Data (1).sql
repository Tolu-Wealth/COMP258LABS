USE [COMP235_Final]

CREATE TABLE [dbo].[BIS_Inventory](
	[Id] [int] IDENTITY(1,1) NOT NULL,
	[SerialNumber] [nvarchar](100) NOT NULL,
	[ItemName] [nvarchar](max) NOT NULL,
	[PurchasedDate] [date] NULL,
	[PONumber] [nvarchar](10) NULL,
	[StudentUse] [bit] NOT NULL,
	[Condition] [nvarchar](200) NOT NULL,
PRIMARY KEY([Id]))	
GO

INSERT INTO [dbo].[BIS_Inventory]
           ([SerialNumber], [ItemName], [PurchasedDate], [PONumber], [StudentUse], [Condition])
VALUES ('1PASH8374920012', 'Meta Quest 2 - 128GB', '2023-03-15', 'PO-2023001', 1, 'Good - Minor scratches on lens cover')
GO

INSERT INTO [dbo].[BIS_Inventory]
           ([SerialNumber], [ItemName], [PurchasedDate], [PONumber], [StudentUse], [Condition])
VALUES ('3MXQT9182736450', 'Meta Quest 3 - 512GB', '2024-01-22', 'PO-2024005', 1, 'Excellent - Like new condition')
GO

INSERT INTO [dbo].[BIS_Inventory]
           ([SerialNumber], [ItemName], [PurchasedDate], [PONumber], [StudentUse], [Condition])
VALUES ('RPI4B8GB20220847', 'Raspberry Pi 4 Model B - 8GB', '2022-11-08', 'PO-2022034', 1, 'Good - Functional, missing SD card')
GO

INSERT INTO [dbo].[BIS_Inventory]
           ([SerialNumber], [ItemName], [PurchasedDate], [PONumber], [StudentUse], [Condition])
VALUES ('RPI5EM16GB240312', 'Raspberry Pi 5 - 16GB', '2024-06-30', 'PO-2024018', 0, 'Excellent - Sealed in original packaging')
GO

INSERT INTO [dbo].[BIS_Inventory]
           ([SerialNumber], [ItemName], [PurchasedDate], [PONumber], [StudentUse], [Condition])
VALUES ('HL2MS7463819200', 'Microsoft HoloLens 2', '2023-09-10', 'PO-2023047', 0, 'Fair - Headband adjustment worn, display intact')
GO

