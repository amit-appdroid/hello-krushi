// const BannerScroll = firebase.firestore().collection("BannerCategory").orderBy("prNo", "asc");
// let originalCollection = [];

// async function getScrollSetup() {
//     try {
//         const querySnapshot = await BannerScroll.get();
//         querySnapshot.forEach((doc) => {
//             $("#ChooseCateScroll-ONE").append(`<option value="${doc.data().name}">${doc.data().name}</option>`);
//             $("#ChooseCateScroll-TWO").append(`<option value="${doc.data().name}">${doc.data().name}</option>`);
//         })
//         originalCollection = querySnapshot.docs.map((doc) => ({ id: doc.id, ...doc.data() }));

//         const userListTable = document.getElementById('UserListTable');
//         const noProduct = document.getElementById('NoProduct');
//         document.getElementById('RenderScrolls').classList.remove('d-none');
//         userListTable.style.display = originalCollection.length > 0 ? "block" : "none";
//         noProduct.style.display = originalCollection.length > 0 ? "none" : "flex";

//         renderCategoryScroll();
//     } catch (error) {
//         console.error("Error fetching BannerCategory:", error);
//     }
// }


// function renderCategoryScroll() {
//     originalCollection.forEach((data) => {
//         data.prNo === 1 ? $("#ChooseCateScroll-ONE").val() =  data.name : $("#ChooseCateScroll-ONE").val() =  data.name;
//         data.prNo === 2 ? $("#ChooseCateScroll-TWO").val() =  data.name : $("#ChooseCateScroll-TWO").val() =  data.name;
//     })
// }


// function renderCategoryScroll() {
//     const renderScrolls = document.getElementById('RenderScrolls');
//     renderScrolls.innerHTML = '';
//     originalCollection.forEach((data) => {
//         const selectId = `renderPriority-${data.id}-${data.prNo}`;
//         let optionsHTML = '';

//         // Create options based on the number of documents
//         for (let i = 1; i <= originalCollection.length; i++) {
//             const isSelected = i === data.prNo ? "selected" : "";
//             optionsHTML += `<option value="${i}" ${isSelected}>${i}</option>`;
//         }

//         renderScrolls.innerHTML += `
//             <div class="col-12 col-lg-3 col-xl-3 col-sm-12 col-md-3 p-2">
//                 <div class="card shadow-sm border-0 rounded-5">
//                     <div class="card-header border-0 shadow-none bg-transparent text-right">
//                         <h5>#${data.prNo}</h6>
//                     </div>
//                     <div class="card-body p-0 m-0">
//                         <h4 class="text-center">${data.name}</h4>
//                         <div class="d-flex align-items-center justify-content-center p-1 mb-2">
//                             <select id="${selectId}" class="form-control form-control-sm border-success shadow-none rounded-2 w-50">
//                                 <option value="" disabled>Priority</option>
//                                 ${optionsHTML}
//                             </select>
//                         </div>
//                     </div>
//                 </div>
//             </div>
//         `;
//     });

//     // Add event listener to handle option change
//     originalCollection.forEach((data) => {
//         const selectId = `renderPriority-${data.id}-${data.prNo}`;
//         const selectElement = document.getElementById(selectId);

//         selectElement.addEventListener('change', async (event) => {
//             const selectedValue = parseInt(event.target.value);

//             // Find the document with the selected prNo
//             const selectedDocument = originalCollection.find(doc => doc.prNo === selectedValue);

//             // Swap the prNo values
//             if (selectedDocument) {
//                 const tempPrNo = selectedDocument.prNo;
//                 selectedDocument.prNo = data.prNo;
//                 data.prNo = tempPrNo;

//                 // Update the 'prNo' field in Firestore
//                 await Promise.all([
//                     firebase.firestore().collection("BannerCategory").doc(data.id).update({ prNo: data.prNo }),
//                     firebase.firestore().collection("BannerCategory").doc(selectedDocument.id).update({ prNo: selectedDocument.prNo })
//                 ]);

//                 // Rerender the category scrolls after swapping
//                 renderCategoryScroll();
//             }
//         });
//     });
// }

// getScrollSetup();

// const BannerScroll = firebase.firestore().collection("BannerCategory").orderBy("prNo", "asc");
// let originalCollection = [];

// const chooseCateScrollOne = $("#ChooseCateScroll-ONE");
// const chooseCateScrollTwo = $("#ChooseCateScroll-TWO");
// var TempAFirstID = '';
// var TempASecondID = '';
// var TempFirstNumber = 0;
// var TempSecondNumber = 0;

// async function getScrollSetup() {
//     try {
//         const querySnapshot = await BannerScroll.get();
//         chooseCateScrollOne.append('<option value="" selected disabled>Choose Priority Category</option>');
//         chooseCateScrollTwo.append('<option value="" selected disabled>Choose Priority Category</option>');

//         originalCollection = querySnapshot.docs.map((doc) => ({ id: doc.id, ...doc.data() }));

//         const userListTable = document.getElementById('UserListTable');
//         const noProduct = document.getElementById('NoProduct');
//         const renderScrolls = document.getElementById('RenderScrolls');

//         renderScrolls.classList.remove('d-none');
//         userListTable.style.display = originalCollection.length > 0 ? "block" : "none";
//         noProduct.style.display = originalCollection.length > 0 ? "none" : "flex";
//         renderOptions();
//     } catch (error) {
//         console.error("Error fetching BannerCategory:", error);
//     }
// }

// function renderOptions() {
//     chooseCateScrollOne.empty();
//     chooseCateScrollTwo.empty();
//     originalCollection.forEach((data) => {
//         chooseCateScrollOne.append(`<option value="${data.name}" data-number="1" data-id="${data.id}">${data.name}</option>`);
//     });
//     updateSelectOptions();
//     renderCategoryScroll();
// }

// function updateSelectOptions() {
//     const selectedValue = chooseCateScrollOne.val();
//     chooseCateScrollTwo.empty().append('<option value="" selected disabled>Choose Priority Category</option>');
//     originalCollection.forEach((doc) => {
//         if (doc.name !== selectedValue) {
//             chooseCateScrollTwo.append(`<option value="${doc.name}" data-number="2" data-id="${doc.id}">${doc.name}</option>`);
//         }
//     });
// }

// function renderCategoryScroll() {
//     originalCollection.forEach((data) => {
//         if (data.prNo === 1) {
//             chooseCateScrollOne.val(data.name);
//             TempFirstNumber = data.prNo;
//             TempAFirstID = data.id;
//         }
//         if (data.prNo === 2) {
//             chooseCateScrollTwo.val(data.name);
//             TempSecondNumber = data.prNo;
//             TempASecondID = data.id
//         }
//     });
// }

// getScrollSetup();

// chooseCateScrollOne.on('change', function () {
//     updateSelectOptions();
// });

// function attachChangeEvent() {
//     chooseCateScrollOne.on('change', function () {
//         updateSelectOptions();
//     });
// }

// attachChangeEvent();

// async function clickToUpdateScrolls() {

//     const ScrollOneID = chooseCateScrollOne.find(':selected').data('id');
//     const ScrollTwoID = chooseCateScrollTwo.find(':selected').data('id');

//     const ScrollOneNumber = chooseCateScrollOne.find(':selected').data('number');
//     const ScrollTwoNumber = chooseCateScrollTwo.find(':selected').data('number');


//     // Swap the prNo values when updating
//     const documentOne = originalCollection.find(doc => doc.id === ScrollOneID);
//     const documentTwo = originalCollection.find(doc => doc.id === ScrollTwoID);


//     if (chooseCateScrollOne.val() && chooseCateScrollTwo.val()) {
//         if (documentOne && documentTwo) {

//             const tempPrNo1 = documentOne.prNo;
//             const tempPrNo2 = documentTwo.prNo;

//             // Update the documents in the Firestore collection
//             await firebase.firestore().collection("BannerCategory").doc(ScrollOneID).update({ prNo: Number(ScrollOneNumber) });
//             await firebase.firestore().collection("BannerCategory").doc(ScrollTwoID).update({ prNo: Number(ScrollTwoNumber) });
//             await firebase.firestore().collection("BannerCategory").doc(TempAFirstID).update({ prNo: tempPrNo1 });
//             await firebase.firestore().collection("BannerCategory").doc(TempASecondID).update({ prNo: tempPrNo2 });
//             console.log('updated')
//         }

//         // Clear and re-fetch the data to re-render the category scrolls after swapping
//         chooseCateScrollOne.empty('');
//         chooseCateScrollTwo.empty('');
//         window.location.reload();
//     } else {
//         swal("Danger", "Can you please select two categories for scroll option...", "error");
//     }

// }




const BannerScroll = firebase.firestore().collection("BannerCategory").orderBy("prNo", "asc");
let originalCollection = [];

const chooseCateScrollOne = $("#ChooseCateScroll-ONE");
const chooseCateScrollTwo = $("#ChooseCateScroll-TWO");
let TempAFirstID = '';
let TempASecondID = '';
let TempFirstNumber = 0;
let TempSecondNumber = 0;

async function getScrollSetup() {
    try {
        const querySnapshot = await BannerScroll.get();
        chooseCateScrollOne.append('<option value="" selected disabled>Choose Priority Category</option>');
        chooseCateScrollTwo.append('<option value="" selected disabled>Choose Priority Category</option>');

        originalCollection = querySnapshot.docs.map((doc) => ({ id: doc.id, ...doc.data() }));

        const userListTable = document.getElementById('UserListTable');
        const noProduct = document.getElementById('NoProduct');
        const renderScrolls = document.getElementById('RenderScrolls');

        renderScrolls.classList.remove('d-none');
        userListTable.style.display = originalCollection.length > 0 ? "block" : "none";
        noProduct.style.display = originalCollection.length > 0 ? "none" : "flex";
        renderOptions();
    } catch (error) {
        console.error("Error fetching BannerCategory:", error);
    }
}

function renderOptions() {
    chooseCateScrollOne.empty();
    chooseCateScrollTwo.empty();
    originalCollection.forEach((data) => {
        chooseCateScrollOne.append(`<option value="${data.name}" data-number="1" data-id="${data.id}">${data.name}</option>`);
    });
    updateSelectOptions();
    renderCategoryScroll();
}

function updateSelectOptions() {
    const selectedValue = chooseCateScrollOne.val();
    chooseCateScrollTwo.empty().append('<option value="" selected disabled>Choose Priority Category</option>');
    originalCollection.forEach((doc) => {
        if (doc.name !== selectedValue) {
            chooseCateScrollTwo.append(`<option value="${doc.name}" data-number="2" data-id="${doc.id}">${doc.name}</option>`);
        }
    });
}

function renderCategoryScroll() {
    originalCollection.forEach((data) => {
        if (data.prNo === 1) {
            chooseCateScrollOne.val(data.name);
            TempAFirstID = data.id;
        }
        if (data.prNo === 2) {
            chooseCateScrollTwo.val(data.name);
            TempASecondID = data.id;
        }
    });
}

getScrollSetup();

chooseCateScrollOne.on('change', function () {
    updateSelectOptions();
});

async function clickToUpdateScrolls() {
    const ScrollOneID = chooseCateScrollOne.find(':selected').data('id');
    const ScrollTwoID = chooseCateScrollTwo.find(':selected').data('id');

    if (chooseCateScrollOne.val() && chooseCateScrollTwo.val()) {
        document.getElementById('renderToUpdate').innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i>';
        const ScrollOnePrNo = chooseCateScrollOne.find(':selected').data('number');
        const ScrollTwoPrNo = chooseCateScrollTwo.find(':selected').data('number');

        const documentOne = originalCollection.find(doc => doc.id === ScrollOneID);
        const documentTwo = originalCollection.find(doc => doc.id === ScrollTwoID);

        console.log(documentOne.id, documentOne.prNo, documentTwo.id, documentTwo.prNo);
        console.log(ScrollOneID, ScrollOnePrNo, ScrollTwoID, ScrollTwoPrNo);
        console.log(TempAFirstID, TempFirstNumber, TempASecondID, TempSecondNumber);


        updatePrNo(TempAFirstID, documentOne.prNo);
        updatePrNo(TempASecondID, documentTwo.prNo);
        updatePrNo(ScrollOneID, ScrollOnePrNo);
        updatePrNo(ScrollTwoID, ScrollTwoPrNo);
        setTimeout(() => {
            document.getElementById('renderToUpdate').innerHTML = 'Update';
            window.location.reload();
        }, 2000)

    } else {
        swal("Danger", "Please select two categories for scroll options.", "error");
    }
}

function updatePrNo(ID, PRNO) {
    console.log(PRNO, ID)
    firebase.firestore().collection("BannerCategory").doc(ID).update({ prNo: PRNO }).then(() => {
        console.log('Categories swapped successfully');
    })
}


// const selectElement = document.getElementById(selectId);

// selectElement.addEventListener('change', async (event) => {
//     const selectedValue = parseInt(event.target.value);

//     // Find the document with the selected prNo
//     const selectedDocument = originalCollection.find(doc => doc.prNo === selectedValue);

//     // Swap the prNo values
//     if (selectedDocument) {
//         const tempPrNo = selectedDocument.prNo;
//         selectedDocument.prNo = data.prNo;
//         data.prNo = tempPrNo;

//         // Update the 'prNo' field in Firestore
//         await Promise.all([
//             firebase.firestore().collection("BannerCategory").doc(data.id).update({ prNo: data.prNo }),
//             firebase.firestore().collection("BannerCategory").doc(selectedDocument.id).update({ prNo: selectedDocument.prNo })
//         ]);

//         // Rerender the category scrolls after swapping
//         renderCategoryScroll();
//     }
// });